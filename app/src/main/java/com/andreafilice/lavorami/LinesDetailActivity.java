package com.andreafilice.lavorami;

import static com.andreafilice.lavorami.MainActivity.threadManager;
import static com.andreafilice.lavorami.WorkAdapter.translateStrings;
import static com.andreafilice.lavorami.ActivityUtils.getMetaData;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.transition.ChangeBounds;
import android.transition.Transition;
import android.transition.TransitionListenerAdapter;
import android.transition.TransitionManager;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.andreafilice.lavorami.supabase.SupabaseAPI;
import com.andreafilice.lavorami.supabase.SupabaseAuthenticator;
import com.andreafilice.lavorami.supabase.SupabaseDataManager;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.flexbox.FlexboxLayout;
import com.mapbox.maps.MapView;
import com.mapbox.geojson.Feature;
import com.mapbox.geojson.Point;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import androidx.core.graphics.drawable.DrawableCompat;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.shape.ShapeAppearanceModel;
import com.mapbox.maps.QueriedRenderedFeature;
import com.mapbox.maps.RenderedQueryGeometry;
import com.mapbox.maps.RenderedQueryOptions;
import com.mapbox.maps.ScreenBox;
import com.mapbox.maps.ScreenCoordinate;
import com.mapbox.maps.plugin.gestures.GesturesUtils;
import com.mapbox.maps.plugin.gestures.OnMapClickListener;

import org.jetbrains.annotations.NotNull;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class LinesDetailActivity extends AppCompatActivity {
    private String nomeLinea;
    private String tipoDiLinea;
    private String selectedBranch = null;
    private View lavoriNested;
    private View interscambiNested;
    private View lavoriWrapper;
    private View interscambiWrapper;
    private VariablesDescriptor strikeCDNResponse;
    private View arriviWrapper;
    private View arriviNested;
    private LinearLayout interscambiLoadingState;
    private AutoCompleteTextView dropdownFermate;
    private RecyclerView arriviRecyclerView;
    private ProgressBar arriviProgressBar;
    private LinearLayout arriviEmptyState;
    private ChipGroup detActionGroup;
    private GTFSHelper.GTFSRoute routeData;
    private GTFSRealtime.Snapshot rtSnapshot;
    private String selectedStopId;
    private int coloreLinea;
    private boolean foundAtLeastOne = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable arriviRunnable;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler interchangeHandler = new Handler(Looper.getMainLooper());
    private volatile boolean interscambiPreloaded = false;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private MapView mapViewRef;
    private MapView pendingMapView;
    private boolean mapAlreadyLoaded = false;
    private boolean strikeFetchAttempted = false;
    private boolean modalitaRitorno = false;
    boolean workContainingTimetablesModifications = false;
    private TextView txtDirezioneMappa;
    private List<MetroStation> ultimeStazioniDisegnate;
    private Map<String, String> dizionarioAbbreviazioni = Map.of(
        "p.le", "piazzale",
        "p.za", "piazza",
        "p.ta", "porta",
        "v.le", "viale",
        "c.so", "corso",
        "l.go", "largo",
        "m.te", "monte",
        "s.",   "san",
        "osp.",   "ospedale",
        "p.",   "principe"
    );

    SessionManager sessionManager;
    SupabaseAPI api;
    Retrofit retrofitAPI;
    private String SupabaseANON, SupabaseURL;
    private volatile Typeface cachedInterTypeface;
    private volatile Typeface cachedFontMainTypeface;

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        recreate();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        MapboxHelper.init(getMetaData(this, "MAPBOX_KEY"));
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lines_detail);

        //*LOCK THE ORIENTATION
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        detActionGroup = findViewById(R.id.detActionGroup);

        Chip chipMappa = findViewById(R.id.chipMappa);
        Chip chipLavori = findViewById(R.id.chipLavoriInCorso);
        Chip chipInterscambi = findViewById(R.id.chipInterscambi);
        Chip chipArrivi = findViewById(R.id.chipArrivi);

        CardView cardMappa = findViewById(R.id.mapCard);
        LinearLayout containerLavori = findViewById(R.id.containerLavori);
        LinearLayout containerInterscambi = findViewById(R.id.containerInterscambi);
        ArrayList<String> busLinesWithMap = new ArrayList<>(Arrays.asList("z301", "z304", "z305", "z307", "z309", "z310", "z311", "z312", "z313", "z314", "z315", "z317", "z318", "z319", "z321", "z322", "z323", "z501", "z509", "z510", "z515", "z516", "z551", "z552", "z553", "z554", "z555", "z556", "z557", "z559", "z560", "z601", "z602", "z603", "z606", "z611", "z612", "z616", "z617", "z618", "z619", "z620", "z621", "z622", "z625", "z627", "z636", "z641", "z642", "z643", "z644", "z646", "z647", "z649", "z6C3"));

        ArrayList<String> busWithMapsNotInRelease = new ArrayList<>(Arrays.asList());
        busLinesWithMap.addAll(busWithMapsNotInRelease);

        lavoriNested = findViewById(R.id.lavoriNested);
        interscambiNested = findViewById(R.id.interscambiNested);
        lavoriWrapper = findViewById(R.id.lavoriSezioneWrapper);
        interscambiWrapper = findViewById(R.id.interscambiWrapper);
        interscambiLoadingState = findViewById(R.id.interscambiLoadingState);

        arriviWrapper = findViewById(R.id.arriviWrapper);
        arriviNested = findViewById(R.id.arriviNested);
        dropdownFermate = findViewById(R.id.dropdownFermate);
        arriviRecyclerView = findViewById(R.id.arriviRecyclerView);
        arriviProgressBar = findViewById(R.id.arriviProgressBar);
        arriviEmptyState = findViewById(R.id.arriviEmptyState);

        arriviRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chipMappa.setChecked(true);
        updateChipGroupSizes(detActionGroup);

        nomeLinea = getIntent().getStringExtra("NOME_LINEA");
        tipoDiLinea = getIntent().getStringExtra("TIPO_DI_LINEA");

        if (nomeLinea == null) {
            Uri deepLinkData = getIntent().getData();
            if (deepLinkData != null) {
                nomeLinea = deepLinkData.getQueryParameter("nome");
                tipoDiLinea = deepLinkData.getQueryParameter("tipo");
            }
        }

        if (nomeLinea == null) nomeLinea = "M1";
        if (tipoDiLinea == null) tipoDiLinea = "Metro " + nomeLinea;
        if (tipoDiLinea.contains("z") && !(busLinesWithMap.contains(nomeLinea))){
            chipMappa.setVisibility(View.GONE);
            chipInterscambi.setVisibility(View.GONE);
            cardMappa.setVisibility(View.GONE);
            containerInterscambi.setVisibility(View.GONE);
            containerLavori.setVisibility(View.VISIBLE);
            caricaEventiFiltrati();

            if(!tipoDiLinea.contains(getString(R.string.tramLinesScroll)))
                caricaFermateInterscambio();

            chipMappa.setChecked(false);
            chipLavori.setChecked(true);
            chipInterscambi.setChecked(false);
            chipArrivi.setChecked(false);
        }

        if(tipoDiLinea.contains("Movibus") || tipoDiLinea.contains("STAV") || tipoDiLinea.contains("STAR") || tipoDiLinea.contains("NET") || tipoDiLinea.contains("Autoguidovie")){
            caricaFermateInterscambio();
            chipInterscambi.setVisibility(View.GONE);
        }

        if(busLinesWithMap.contains(nomeLinea) && !DataManager.getBoolData(DataKeys.KEY_BUS_TUTORIAL_SHOWN, false)){
            showDialogTutorialBus();
            DataManager.saveBoolData(DataKeys.KEY_BUS_TUTORIAL_SHOWN, true);
        }
        else if(isLineaTram() && !DataManager.getBoolData(DataKeys.KEY_TRAM_TUTORIAL_SHOWN, false)){
            showDialogTutorialTram();
            DataManager.saveBoolData(DataKeys.KEY_TRAM_TUTORIAL_SHOWN, true);
        }

        cachedInterTypeface = ResourcesCompat.getFont(this, R.font.inter);
        cachedFontMainTypeface = ResourcesCompat.getFont(this, R.font.font_main);

        Typeface typeface = getInterTypeface();
        chipMappa.setTypeface(typeface, Typeface.BOLD);
        chipLavori.setTypeface(typeface, Typeface.BOLD);
        chipInterscambi.setTypeface(typeface, Typeface.BOLD);
        chipArrivi.setTypeface(typeface, Typeface.BOLD);

        aggiornaUI();

        MapView mapView = findViewById(R.id.mapView);
        MapboxHelper.loadMap(mapView, isDarkMode(), mapViewReady -> {
            pendingMapView = mapViewReady;
            checkIfReadyToLoadMap();
        });

        sessionManager = new SessionManager(this);

        //*GET METADATA
        /// In this section of the code, we initialize the SupabaseURL and SupabaseANON variables for performance boost.
        SupabaseANON = getMetaData(this, "supabaseANON");
        SupabaseURL = getMetaData(this, "supabaseURL");

        /// In this section of the code, we initialize the Supabase Server from the keys of the .env file.
        if(SupabaseURL != null){
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.NONE);
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .authenticator(new SupabaseAuthenticator(this, SupabaseANON, SupabaseURL))
                    .build();

            retrofitAPI = new Retrofit.Builder()
                    .baseUrl(SupabaseURL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();

            api = retrofitAPI.create(SupabaseAPI.class);
        }
        else
            Toast.makeText(this, getString(R.string.connectionErrorToast), Toast.LENGTH_SHORT).show();


        chipMappa.setOnClickListener(v -> {
            ActivityUtils.triggerFeedback(this);
            if (!chipMappa.isChecked()) {
                if (busLinesWithMap.contains(nomeLinea)) showDialogTutorialBus();
                else if (isLineaTram()) showDialogTutorialTram();
            }
            
            chipMappa.setChecked(true);
            dismissActiveBranchDialog();

            cardMappa.setVisibility(View.VISIBLE);
            containerLavori.setVisibility(View.GONE);
            containerInterscambi.setVisibility(View.GONE);

            lavoriWrapper.setVisibility(View.GONE);
            lavoriNested.setVisibility(View.GONE);
            interscambiWrapper.setVisibility(View.GONE);
            interscambiNested.setVisibility(View.GONE);
            arriviWrapper.setVisibility(View.GONE);
            arriviNested.setVisibility(View.GONE);

            findViewById(R.id.lavoriSezioneWrapper).setVisibility(View.GONE);
            findViewById(R.id.emptyViewContainer).setVisibility(View.GONE);

            if (!chipLavori.isChecked() && !chipMappa.isChecked() && !chipInterscambi.isChecked()) {
                chipMappa.setChecked(true);
                chipLavori.setChecked(false);
                chipInterscambi.setChecked(false);
                chipArrivi.setChecked(false);
            }

            updateChipGroupSizes(detActionGroup);
        });

        chipLavori.setOnClickListener(v -> {
            ActivityUtils.triggerFeedback(this);
            chipLavori.setChecked(true);
            dismissActiveBranchDialog();

            cardMappa.setVisibility(View.GONE);
            containerLavori.setVisibility(View.VISIBLE);
            containerInterscambi.setVisibility(View.GONE);

            interscambiWrapper.setVisibility(View.GONE);
            interscambiNested.setVisibility(View.GONE);
            arriviWrapper.setVisibility(View.GONE);
            arriviNested.setVisibility(View.GONE);

            caricaEventiFiltrati();
            updateChipGroupSizes(detActionGroup);
        });

        chipInterscambi.setOnClickListener(v -> {
            ActivityUtils.triggerFeedback(this);
            chipInterscambi.setChecked(true);

            cardMappa.setVisibility(View.GONE);
            containerLavori.setVisibility(View.GONE);
            containerInterscambi.setVisibility(View.VISIBLE);

            lavoriWrapper.setVisibility(View.GONE);
            lavoriNested.setVisibility(View.GONE);
            arriviWrapper.setVisibility(View.GONE);
            arriviNested.setVisibility(View.GONE);
            findViewById(R.id.emptyViewContainer).setVisibility(View.GONE);

            caricaInterscambiLinee();
            updateChipGroupSizes(detActionGroup);
        });

        chipArrivi.setOnClickListener(v -> {
            ActivityUtils.triggerFeedback(this);
            chipArrivi.setChecked(true);

            cardMappa.setVisibility(View.GONE);
            containerLavori.setVisibility(View.GONE);
            containerInterscambi.setVisibility(View.GONE);

            lavoriWrapper.setVisibility(View.GONE);
            lavoriNested.setVisibility(View.GONE);
            interscambiWrapper.setVisibility(View.GONE);
            interscambiNested.setVisibility(View.GONE);

            findViewById(R.id.emptyViewContainer).setVisibility(View.GONE);
            arriviWrapper.setVisibility(View.VISIBLE);
            arriviNested.setVisibility(View.VISIBLE);

            updateChipGroupSizes(detActionGroup);
        });

        ImageButton btnBack = findViewById(R.id.buttonBack);
        btnBack.setOnClickListener(v -> finish());

        //*FETCH METRO STATUS
        /// In this section of the code, we fetch from our cdn the Realtime Status
        TextView lineRegolareTxt = findViewById(R.id.lineRegolareTxt);
        ImageView lineaRegolareIcon = findViewById(R.id.lineaRegolareIcon);
        LinearLayout lineaRegolareLayout = findViewById(R.id.lineaRegolareLayout);

        checkForMetroStatus(nomeLinea, lineRegolareTxt, lineaRegolareIcon, lineaRegolareLayout);

        //*FETCH VARS
        /// In this section of the code, we fetch the variables from the .json file in cdn
        APIWorks apiworks = RetrofitManager.get().create(APIWorks.class);

        apiworks.getStrike().enqueue(new Callback<VariablesDescriptor>() {
            @Override
            public void onResponse(Call<VariablesDescriptor> call, Response<VariablesDescriptor> response) {
                strikeFetchAttempted = true;
                if (response.isSuccessful()) {
                    strikeCDNResponse = response.body();
                    aggiornaInfoSuperiori();
                    fetchDeviations(strikeCDNResponse);
                    preloadInterscambi();
                }
                checkIfReadyToLoadMap();
            }

            @Override
            public void onFailure(Call<VariablesDescriptor> call, Throwable t) {
                strikeFetchAttempted = true;
                aggiornaInfoSuperiori();
                Toast.makeText(LinesDetailActivity.this, getString(R.string.unknownErrorToast), Toast.LENGTH_SHORT).show();
                checkIfReadyToLoadMap();
            }
        });

        //*SAVE TO "YOUR LINES"
        /// In this section we save the line currently selected to the Array of "your lines".
        updateSavedLines();

        //*CHIP BACKGROUND COLOR
        /// In this section of the code we setup the Chip Background color when selected and when is not selected.
        coloreLinea = ContextCompat.getColor(this, (nomeLinea.equalsIgnoreCase("S12") ? R.color.GRAY : StationDB.getLineColor(this, nomeLinea)));
        int coloreDefault = ContextCompat.getColor(this, R.color.background_app);

        ColorStateList chipBgColor = new ColorStateList(
            new int[][]{
                new int[]{ android.R.attr.state_checked },
                new int[]{ -android.R.attr.state_checked }
            },
            new int[]{ coloreLinea, coloreDefault }
        );
        chipMappa.setChipBackgroundColor(chipBgColor);
        chipLavori.setChipBackgroundColor(chipBgColor);
        chipInterscambi.setChipBackgroundColor(chipBgColor);
        chipArrivi.setChipBackgroundColor(chipBgColor);

        // CHIP ICON COLOR
        ColorStateList chipIconColors = new ColorStateList(
            new int[][] {
                new int[]{ android.R.attr.state_checked },
                new int[]{ -android.R.attr.state_checked }
            },
            new int[] {
                ContextCompat.getColor(this, R.color.White),
                coloreLinea
            }
        );
        chipMappa.setChipIconTint(chipIconColors);
        chipLavori.setChipIconTint(chipIconColors);
        chipInterscambi.setChipIconTint(chipIconColors);
        chipArrivi.setChipIconTint(chipIconColors);

        // CHIP TEXT COLOR
        ColorStateList chipTextColor = new ColorStateList(
            new int[][]{
                new int[]{ android.R.attr.state_checked },
                new int[]{ -android.R.attr.state_checked }
            },
            new int[]{
                ContextCompat.getColor(this, R.color.White),
                Color.TRANSPARENT
            }
        );
        chipMappa.setTextColor(chipTextColor);
        chipLavori.setTextColor(chipTextColor);
        chipInterscambi.setTextColor(chipTextColor);
        chipArrivi.setTextColor(chipTextColor);

        //*ACCESSIBILITY RATE
        /// In this section of the code, we get the current accessibility rate of the line in question.
        String rate = getAccessibility(nomeLinea);
        TextView accessibilityText = findViewById(R.id.accessibilityText);
        ImageView iconAccessibility = findViewById(R.id.iconAccessibility);
        ImageView infoIconMetro = findViewById(R.id.infoIconMetro);
        LinearLayout lineAccessibilityLayout = findViewById(R.id.lineAccessibilityLayout);

        accessibilityText.setText(rate);

        if(rate.equalsIgnoreCase(getString(R.string.fullyAccessible))) {
            iconAccessibility.setImageResource(R.drawable.ic_checkmark);
            iconAccessibility.setImageTintList(ContextCompat.getColorStateList(this, R.color.M2));
        }
        else if(rate.equalsIgnoreCase(getString(R.string.partiallyTitle))) {
            iconAccessibility.setImageResource(R.drawable.ic_warning);
            iconAccessibility.setImageTintList(ContextCompat.getColorStateList(this, R.color.M3));
        }
        else {
            iconAccessibility.setImageResource(R.drawable.ic_xmark);
            iconAccessibility.setImageTintList(ContextCompat.getColorStateList(this, R.color.redMetro));
        }
        infoIconMetro.setOnClickListener(v -> ActivityUtils.changeActivity(this, InfoAccessibility.class));

        //*DISABLE THIS FEATURE FOR BUS LINES.
        if(nomeLinea.contains("z")){
            lineAccessibilityLayout.setVisibility(View.GONE);
            findViewById(R.id.dividerAccessibility).setVisibility(View.GONE);
        }

        //*WIDGET SELECTION
        /// In this section of the code, we handle the Widget Selection for different lines
        ImageButton addToWidget = findViewById(R.id.buttonAddInWidget);

        boolean isCurrentlyInWidget = nomeLinea.equals(DataManager.getStringData(DataKeys.KEY_LINE_WIDGET, ""));
        if (isCurrentlyInWidget) {
            addToWidget.setImageResource(R.drawable.ic_added_line_widget);
            addToWidget.setImageTintList(ColorStateList.valueOf(getColor(R.color.S6)));
        }
        else {
            addToWidget.setImageResource(R.drawable.ic_add_line_widget);
            addToWidget.setImageTintList(ColorStateList.valueOf(getColor(R.color.text_primary)));
        }

        addToWidget.setOnClickListener(v -> {
            boolean isInWidget = nomeLinea.equals(DataManager.getStringData(DataKeys.KEY_LINE_WIDGET, ""));

            ActivityUtils.triggerFeedback(this);
            addToWidget.startAnimation(AnimationUtils.loadAnimation(this, R.anim.scale_down_up));

            if (isInWidget) {
                DataManager.saveStringData(DataKeys.KEY_LINE_WIDGET, "");
                addToWidget.setImageResource(R.drawable.ic_add_line_widget);
                addToWidget.setImageTintList(ColorStateList.valueOf(getColor(R.color.text_primary)));

                WidgetLines.refreshAllWidgets(this);
                return;
            }

            DialogHelper.createDefaultDialog(this, getString(R.string.widget_line_added_title), getString(R.string.widget_line_added_description, nomeLinea));

            addToWidget.setImageResource(R.drawable.ic_added_line_widget);
            addToWidget.setImageTintList(ColorStateList.valueOf(getColor(R.color.S6)));

            DataManager.saveStringData(DataKeys.KEY_LINE_WIDGET, nomeLinea);

            WidgetLines.refreshAllWidgets(this);
        });
    }

    private String getRealtimeUrl() {
        if (nomeLinea == null) return null;
        String lineaName = nomeLinea.toLowerCase(java.util.Locale.ROOT);

        return (lineaName.startsWith("z2") || lineaName.startsWith("z4")) ? "https://proxy.busone.app/autoguidovie/gtfs-rt/trip-updates.json" : null;
    }

    private GTFSRealtime.Snapshot freshRealtime() {return (rtSnapshot != null && rtSnapshot.isFresh()) ? rtSnapshot : null;}
    private void refreshRealtime(Runnable onDone) {
        String url = getRealtimeUrl();
        if (url == null) {
            onDone.run();
            return;
        }

        GTFSRealtime.load(url, snap -> runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            if (snap != null) rtSnapshot = snap;

            onDone.run();
        }));
    }

    private CharSequence timeWithDelay(GTFSHelper.Departure dep) {
        if (dep == null || !dep.isRealtime() || dep.delayMinutes == null || dep.delayMinutes == 0) return dep != null ? dep.time : "";

        int delayMinutes = dep.delayMinutes;
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder(dep.time);
        int lenghtSpannable = spannableStringBuilder.length();

        spannableStringBuilder.append("  ").append(delayMinutes > 0 ? "+" + delayMinutes + "'" : delayMinutes + "'");
        spannableStringBuilder.setSpan(new RelativeSizeSpan(0.75f), lenghtSpannable, spannableStringBuilder.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannableStringBuilder.setSpan(new ForegroundColorSpan(Color.parseColor(delayMinutes > 0 ? "#F44336" : "#4CAF50")), lenghtSpannable, spannableStringBuilder.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        return spannableStringBuilder;
    }

    private void bindBusDisclaimer(TextView textView, GTFSHelper.Departure departure) {
        if (textView == null || departure == null) return;

        if (!departure.isRealtime() || departure.delayMinutes == null) {
            textView.setText(R.string.busDisclaimerBadge);
            textView.setTextColor(ContextCompat.getColor(this, R.color.subtitle));

            return;
        }

        int delayMinutes = departure.delayMinutes;
        String scheduledTime = departure.scheduledTime != null ? departure.scheduledTime : departure.time;

        if (delayMinutes > 0) {
            textView.setText(String.format(getString(R.string.busLateText), Math.abs(delayMinutes), scheduledTime));
            textView.setTextColor(getColor(R.color.M1));
        }
        else if (delayMinutes < 0) {
            textView.setText(String.format(getString(R.string.busEarlyText), Math.abs(delayMinutes), scheduledTime));
            textView.setTextColor(getColor(R.color.M2));
        }
        else {
            textView.setText(String.format(getString(R.string.busOnTimeText), scheduledTime));
            textView.setTextColor(getColor(R.color.subtitle));
        }
    }

    private void updateSavedLines() {

        Set<String> linesSaved = new HashSet<>(DataManager.getStringArray(DataKeys.KEY_ARRAY_YOUR_LINES, new HashSet<>()));
        ImageButton buttonAddLine = findViewById(R.id.buttonAddLine);
        Animation scaleUpDown = AnimationUtils.loadAnimation(this, R.anim.scale_down_up);
        boolean isSyncWithCloudEnabled = DataManager.getBoolData(DataKeys.KEY_SAVE_DB_YOUR_LINES, true);

        if(linesSaved.contains(nomeLinea)) {
            buttonAddLine.setImageTintList(ColorStateList.valueOf(getColor(R.color.heartColor)));
            buttonAddLine.setImageResource(R.drawable.ic_heart);

            buttonAddLine.setOnClickListener(v -> {
                linesSaved.remove(nomeLinea);
                DataManager.saveArrayStringsData(DataKeys.KEY_ARRAY_YOUR_LINES, linesSaved);
                if(isSyncWithCloudEnabled) syncYourLinesToSupabase(linesSaved);

                ActivityUtils.triggerFeedback(this);
                buttonAddLine.startAnimation(scaleUpDown);
                buttonAddLine.setImageTintList(ColorStateList.valueOf(getColor(R.color.text_primary)));
                buttonAddLine.setImageResource(R.drawable.ic_heart_empty);
                updateSavedLines();
            });
        }
        else {
            buttonAddLine.setImageTintList(ColorStateList.valueOf(getColor(R.color.text_primary)));
            buttonAddLine.setImageResource(R.drawable.ic_heart_empty);

            buttonAddLine.setOnClickListener(v -> {
                linesSaved.add(nomeLinea);
                DataManager.saveArrayStringsData(DataKeys.KEY_ARRAY_YOUR_LINES, linesSaved);
                if(isSyncWithCloudEnabled) syncYourLinesToSupabase(linesSaved);

                ActivityUtils.triggerFeedback(this);
                buttonAddLine.startAnimation(scaleUpDown);
                buttonAddLine.setImageTintList(ColorStateList.valueOf(getColor(R.color.heartColor)));
                buttonAddLine.setImageResource(R.drawable.ic_heart);
                updateSavedLines();
            });
        }
    }

    private boolean getLineLimitation() {
        /// This method is a refactor one that checks if the current line selected is available ONLY ON WORKING DAYS.

        String[] lineeAttiveLavorativi = {"S2", "S12", "S19"};

        for(String linea: lineeAttiveLavorativi) {
            if(linea.equals(nomeLinea))
                return true;
        }

        return false;
    }

    private void aggiornaUI() {
        TextView lineLimitation = findViewById(R.id.lineLimitation);
        lineLimitation.setVisibility((getLineLimitation()) ? View.VISIBLE : View.GONE);
        TextView detBadge = findViewById(R.id.detBadge);
        TextView detTitolo = findViewById(R.id.detTitolo);

        if(nomeLinea.startsWith("M"))
            detTitolo.setText("Metro " + nomeLinea);
        if(nomeLinea.startsWith("S"))
            detTitolo.setText(getString(R.string.suburban));
        if(nomeLinea.matches("^[1-9][0-9]?$"))
            detTitolo.setText(String.format("%s %s", getString(R.string.tramLinesScroll), nomeLinea));
        if(isLineaTilo())
            detTitolo.setText("TILO");
        if(nomeLinea.startsWith("MXP"))
            detTitolo.setText("Malpensa Express");
        if(nomeLinea.startsWith("z6"))
            detTitolo.setText("Movibus");
        if(nomeLinea.startsWith("z3"))
            detTitolo.setText("NET");
        if(nomeLinea.startsWith("z55") || nomeLinea.startsWith("z56"))
            detTitolo.setText("STAV");
        if(nomeLinea.startsWith("z50") || nomeLinea.startsWith("z51"))
            detTitolo.setText("STAR Mobility");
        if(nomeLinea.startsWith("z4") || nomeLinea.startsWith("z2"))
            detTitolo.setText("Autoguidovie");
        if(nomeLinea.startsWith("z1"))
            detTitolo.setText("AirPullman");
        if(nomeLinea.startsWith("R") && !nomeLinea.equalsIgnoreCase("RE80"))
            detTitolo.setText(getString(R.string.regionalLinesScroll));
        if(nomeLinea.startsWith("RE") && !nomeLinea.equalsIgnoreCase("RE80"))
            detTitolo.setText("Regio Express");
        if(nomeLinea.matches("9[0-3]"))
            detTitolo.setText(getString(R.string.filobusKey) + " " + nomeLinea);
        if(nomeLinea.equals("H"))
            detTitolo.setText("Minimetro");

        detBadge.setText((nomeLinea.startsWith("MXP")) ? "MXP" : nomeLinea);
        int colorResId = StationDB.getLineColor(this, nomeLinea);
        int coloreEffettivo = ContextCompat.getColor(this, colorResId);

        detBadge.getBackground().setTint(coloreEffettivo);
        detBadge.getBackground().setTintMode(PorterDuff.Mode.SRC_IN);
    }

    private void checkIfReadyToLoadMap() {
        if (pendingMapView != null && (strikeCDNResponse != null || strikeFetchAttempted) && !mapAlreadyLoaded) {
            onMapReady(pendingMapView, strikeCDNResponse);
            mapAlreadyLoaded = true;
        }
    }

    private void onMapReady(MapView mapView, VariablesDescriptor cdnData) {
        FrameLayout layoutMaps = findViewById(R.id.googleMapsFrameLayout);
        LinearLayout layoutLoadingMap = findViewById(R.id.loadingMapsFragmentLayout);
        elaboraStazioni(layoutMaps, layoutLoadingMap, mapView, cdnData);

        if(tipoDiLinea.contains("Metro")){
            MapboxHelper.removeScaleAndMoveCompass(mapView);
            findViewById(R.id.lineaRegolareLayout).setVisibility(View.VISIBLE);
        }
    }

    private void elaboraStazioni(FrameLayout layoutMaps, LinearLayout layoutLoadingMap, MapView mapView, VariablesDescriptor cdnData) {
        String[] fermateSospese = (cdnData != null) ? cdnData.getstazioniChiuse() : new String[0];

        List<MetroStation> tutteLeStazioni = new ArrayList<>();
        for (MetroStation s : StationDB.getAllStations()) {
            if (s.getLine().trim().equalsIgnoreCase(nomeLinea.trim()))
                tutteLeStazioni.add(s);
        }

        coloreLinea = ContextCompat.getColor(this, nomeLinea.equalsIgnoreCase("S12") ? R.color.GRAY : StationDB.getLineColor(this, nomeLinea));
        int coloreDefaultText = ContextCompat.getColor(this, R.color.text_primary);
        String hexColor = String.format("#%06X", (0xFFFFFF & coloreLinea));
        String hexColorText = String.format("#%06X", (0xFFFFFF & coloreDefaultText));

        disegnaPolilinea(mapView, tutteLeStazioni, hexColor);
        disegnaMarkers(mapView, tutteLeStazioni, hexColor, hexColorText, fermateSospese);


        GesturesUtils.getGestures(mapView).addOnMapClickListener(new OnMapClickListener() {
            @Override
            public boolean onMapClick(@NonNull Point point) {

                ScreenCoordinate pixel = mapView.getMapboxMap().pixelForCoordinate(point);
                float tolerance = 20f;

                ScreenBox screenBox = new ScreenBox(
                    new ScreenCoordinate(pixel.getX() - tolerance, pixel.getY() - tolerance),
                    new ScreenCoordinate(pixel.getX() + tolerance, pixel.getY() + tolerance)
                );

                mapView.getMapboxMap().queryRenderedFeatures(
                    new RenderedQueryGeometry(screenBox),
                    new RenderedQueryOptions(List.of("marker-layer"), null),
                    expected -> {
                        if (expected.isValue() && !expected.getValue().isEmpty()) {
                            QueriedRenderedFeature queriedFeature = expected.getValue().get(0);
                            Feature clickedFeature = queriedFeature.getQueriedFeature().getFeature();
                            if (nomeLinea.contains("z")) {
                                if (clickedFeature.hasProperty("name")) {
                                    String stationName = clickedFeature.getStringProperty("name");
                                    selezionaFermataDaMappa(stationName);
                                }
                            }
                            else if (isLineaTram()) {
                                if (clickedFeature.hasProperty("name")) {
                                    String stationName = clickedFeature.getStringProperty("name");
                                    apriDettaglioFermata(stationName);
                                }
                            }
                            else {
                                if (clickedFeature.hasProperty("name")) {
                                    String stationName = clickedFeature.getStringProperty("name");

                                    if (isStazioneInCostruzione(stationName)) {
                                        Toast.makeText(LinesDetailActivity.this, getString(R.string.stationConstruction), Toast.LENGTH_SHORT).show();
                                        ActivityUtils.triggerFeedback(LinesDetailActivity.this);
                                        return;
                                    }

                                    selezionaInterscambioDaMappa(stationName);
                                }
                            }
                        }
                    }
                );
                return true;
            }
        });

        if (!tutteLeStazioni.isEmpty()) {
            double latMedia = 0, lngMedia = 0;
            int contate = 0;

            for (MetroStation station : tutteLeStazioni) {
                if (station.getBranch().toLowerCase().contains("- new")) continue;

                latMedia += station.getLatitude();
                lngMedia += station.getLongitude();
                contate++;
            }

            if (contate > 0) {
                latMedia /= contate;
                lngMedia /= contate;
                
                double zoom = (tipoDiLinea.contains(getString(R.string.tramLinesScroll))) || tipoDiLinea.contains(getString(R.string.filobusKey)) ? 12.5 : (isLineaMetro() ? 11.5 : (nomeLinea.equals("H")) ? 14.7 : 10);
                MapboxHelper.setCamera(mapView, latMedia, lngMedia, zoom);
            }
        }

        layoutMaps.setVisibility(View.VISIBLE);
        layoutMaps.setAlpha(0f);
        layoutMaps.animate().alpha(1f).setDuration(300).start();
        layoutLoadingMap.setVisibility(View.GONE);

        mapViewRef = mapView;
        ImageButton positionButton = findViewById(R.id.positionButton);

        positionButton.setImageTintList(ColorStateList.valueOf(coloreLinea));
        positionButton.setOnClickListener(v -> positionButtonClick());

        ///In this section we change the routes only in bus lines with map
        txtDirezioneMappa = findViewById(R.id.txtDirezioneMappa);
        ImageButton changeRouteButton = findViewById(R.id.changeRouteButton);

        boolean isBusLine = nomeLinea != null && nomeLinea.startsWith("z");
        boolean hasRitornoBranch = false;
        for (MetroStation s : tutteLeStazioni) {
            if (s.getBranch() != null && s.getBranch().contains("Ritorno")) {
                hasRitornoBranch = true;
                break;
            }
        }

        if (isBusLine && hasRitornoBranch) {
            changeRouteButton.setVisibility(View.VISIBLE);
            changeRouteButton.setImageTintList(ColorStateList.valueOf(coloreLinea));

            ultimeStazioniDisegnate = tutteLeStazioni;

            aggiornaTestoDirezione(tutteLeStazioni);
            txtDirezioneMappa.setVisibility(View.VISIBLE);

            changeRouteButton.setOnClickListener(v -> {
                ActivityUtils.triggerFeedback(this);
                modalitaRitorno = !modalitaRitorno;

                MapboxHelper.clearAllLineLayers(mapView);
                MapboxHelper.clearMarkers(mapView);

                disegnaPolilinea(mapView, ultimeStazioniDisegnate, hexColor);
                disegnaMarkers(mapView, ultimeStazioniDisegnate, hexColor, hexColorText, fermateSospese);
                aggiornaTestoDirezione(ultimeStazioniDisegnate);
            });

            txtDirezioneMappa.setOnClickListener(v -> {
                ActivityUtils.triggerFeedback(this);
                modalitaRitorno = !modalitaRitorno;

                MapboxHelper.clearAllLineLayers(mapView);
                MapboxHelper.clearMarkers(mapView);

                disegnaPolilinea(mapView, ultimeStazioniDisegnate, hexColor);
                disegnaMarkers(mapView, ultimeStazioniDisegnate, hexColor, hexColorText, fermateSospese);
                aggiornaTestoDirezione(ultimeStazioniDisegnate);
            });
        }
        else {
            changeRouteButton.setVisibility(View.GONE);
            if (txtDirezioneMappa != null) txtDirezioneMappa.setVisibility(View.GONE);
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
            MapboxHelper.enableUserLocation(mapViewRef, false);
    }

    private void disegnaMarkers(MapView mapView, List<MetroStation> stazioni, String hexColor, String hexColorText, String[] fermateSospese) {
        List<Feature> markerFeatures = new ArrayList<>();
        List<String> fermateSospeseList = (fermateSospese != null) ? Arrays.asList(fermateSospese) : Collections.emptyList();

        for (MetroStation station : stazioni) {
            if (station.getName().equalsIgnoreCase("NO_DRAW")) continue;

            String branch = station.getBranch();
            boolean branchHasRitorno = branch != null && branch.contains("Ritorno");
            boolean branchIsOnlyRitorno = branch != null && branch.trim().equalsIgnoreCase("Ritorno");

            boolean includiStazione = modalitaRitorno ? branchHasRitorno : !branchIsOnlyRitorno;
            if (!includiStazione) continue;

            markerFeatures.add(MapboxHelper.makeStationFeature(station.getLatitude(), station.getLongitude(), station.getName(), nomeLinea, fermateSospeseList));
        }

        MapboxHelper.addCircleLayer(mapView, markerFeatures, hexColor, hexColorText);
    }

    private void disegnaPolilinea(MapView mapView, List<MetroStation> stazioni, String hexColor) {
        if (stazioni.size() < 2) return;

        if (modalitaRitorno) disegnaPolilineaRitorno(mapView, stazioni, hexColor);
        else disegnaPolilineaAndata(mapView, stazioni, hexColor);
    }

    private void disegnaPolilineaRitorno(MapView mapView, List<MetroStation> stazioni, String hexColor) {
        List<Point> points = new ArrayList<>();

        for (MetroStation station : stazioni) {
            String branch = station.getBranch();
            if (branch != null && branch.contains("Ritorno"))
                points.add(Point.fromLngLat(station.getLongitude(), station.getLatitude()));
        }

        if (points.size() < 2) return;

        MapboxHelper.addLineLayer(mapView, "line-source-main", "line-layer-main", points, hexColor, false);
    }

    private void disegnaPolilineaAndata(MapView mapView, List<MetroStation> stazioni, String hexColor) {
        List<MetroStation> stazioniFiltrate = new ArrayList<>();
        for (MetroStation s : stazioni) {
            String branch = s.getBranch();
            boolean branchIsOnlyRitorno = branch != null && branch.trim().equalsIgnoreCase("Ritorno");
            if (!branchIsOnlyRitorno) stazioniFiltrate.add(s);
        }

        if (stazioniFiltrate.size() < 2) return;

        List<MetroStation> mainStations = new ArrayList<>();
        Map<String, List<MetroStation>> branchSecondari = new LinkedHashMap<>();

        for (MetroStation station : stazioniFiltrate) {
            String branch = station.getBranch();
            boolean isPartOfMain = branch != null && branch.contains("Main");

            if (isPartOfMain) mainStations.add(station);
            else {
                if (!branchSecondari.containsKey(branch)) branchSecondari.put(branch, new ArrayList<>());
                branchSecondari.get(branch).add(station);
            }
        }

        int index = 0;

        if (mainStations.size() >= 2) {
            List<Point> points = new ArrayList<>();

            for (MetroStation station : mainStations)
                points.add(Point.fromLngLat(station.getLongitude(), station.getLatitude()));

            MapboxHelper.addLineLayer(mapView, "line-source-main", "line-layer-main", points, hexColor, false);
        }

        for (Map.Entry<String, List<MetroStation>> entry : branchSecondari.entrySet()) {
            List<MetroStation> branch = entry.getValue();
            if (branch.isEmpty()) continue;

            boolean isPlanned = entry.getKey().toLowerCase().contains("new") || entry.getKey().toLowerCase().contains("nuova");
            List<MetroStation> pool = isPlanned ? new ArrayList<>(stazioniFiltrate) : new ArrayList<>(mainStations);

            if (isPlanned) pool.removeIf(s -> s.getBranch().equals(entry.getKey()));
            if (pool.isEmpty()) continue;

            MetroStation firstS = branch.get(0), lastS = branch.get(branch.size()-1);
            double fd = Double.MAX_VALUE, ld = Double.MAX_VALUE;

            for (MetroStation station : pool) {
                double d1 = Math.hypot(firstS.getLatitude() - station.getLatitude(), firstS.getLongitude() - station.getLongitude());
                double d2 = Math.hypot(lastS.getLatitude() - station.getLatitude(), lastS.getLongitude() - station.getLongitude());
                if (d1 < fd) fd = d1;
                if (d2 < ld) ld = d2;
            }

            List<MetroStation> oriented = new ArrayList<>(branch);
            if (ld < fd) Collections.reverse(oriented);

            MetroStation junction = null;
            double md = Double.MAX_VALUE;
            for (MetroStation p : pool) {
                double d = Math.hypot(oriented.get(0).getLatitude()-p.getLatitude(), oriented.get(0).getLongitude()-p.getLongitude());
                if (d < md) { md = d; junction = p; }
            }

            if (junction == null) continue;

            List<Point> points = new ArrayList<>();
            points.add(Point.fromLngLat(junction.getLongitude(), junction.getLatitude()));
            for (MetroStation station : oriented)
                points.add(Point.fromLngLat(station.getLongitude(), station.getLatitude()));

            index++;

            MapboxHelper.addLineLayer(mapView, "line-source-branch-" + index, "line-layer-branch-" + index, points, hexColor, isPlanned);
        }
    }

    private void aggiornaTestoDirezione(List<MetroStation> stazioni) {
        if (txtDirezioneMappa == null || stazioni == null || stazioni.isEmpty()) return;

        List<MetroStation> filtrate = new ArrayList<>();
        for (MetroStation station : stazioni) {
            if (station.getName().equalsIgnoreCase("NO_DRAW")) continue;

            String branch = station.getBranch();
            boolean branchHasRitorno = branch != null && branch.contains("Ritorno");
            boolean branchIsOnlyRitorno = branch != null && branch.trim().equalsIgnoreCase("Ritorno");

            if (modalitaRitorno) {
                if (branchHasRitorno) filtrate.add(station);
            }
            else {
                if (!branchIsOnlyRitorno) filtrate.add(station);
            }
        }

        if (filtrate.isEmpty()) {
            txtDirezioneMappa.setText("");
            return;
        }

        String destinazione;
        if (nomeLinea.equalsIgnoreCase("z515")) {
            String currentBranch = (selectedBranch != null) ? selectedBranch : (filtrate.get(0).getBranch() != null ? filtrate.get(0).getBranch() : "Main");
            if (currentBranch.equalsIgnoreCase("main") || currentBranch.toLowerCase().contains("main")) {
                destinazione = getString(R.string.routeCircular);
            } else {
                destinazione = getString(R.string.routeSchool);
            }
        } else {
            if (modalitaRitorno) destinazione = filtrate.get(0).getName();
            else destinazione = filtrate.get(filtrate.size() - 1).getName();
        }

        txtDirezioneMappa.setText(String.format("%s →  %s", getString(R.string.directionTitleArrivals), destinazione));
    }

    private void selezionaFermataDaMappa(String nomeStazioneMappa) {
        if (routeData == null || routeData.stops == null || dropdownFermate == null) {
            Toast.makeText(this, R.string.arrivalsNotLoaded, Toast.LENGTH_SHORT).show();
            return;
        }

        //UI ELEMENTS
        ActivityUtils.triggerFeedback(this);
        findViewById(R.id.mapCard).setVisibility(View.GONE);
        arriviWrapper.setVisibility(View.VISIBLE);
        arriviNested.setVisibility(View.VISIBLE);

        Chip chipMappa = findViewById(R.id.chipMappa);
        Chip chipArrivi = findViewById(R.id.chipArrivi);

        chipArrivi.setChecked(true);
        chipMappa.setChecked(false);

        updateChipGroupSizes(detActionGroup);

        String stopIdTrovato = null;
        String nomeFermataTrovato = null;

        for (Map.Entry<String, GTFSHelper.GTFSStop> entry : routeData.stops.entrySet()) {
            String nomeGTFS = entry.getValue().name;

            if (nomeGTFS.equalsIgnoreCase(nomeStazioneMappa)) {
                stopIdTrovato = entry.getKey();
                nomeFermataTrovato = nomeGTFS;
                break;
            }
        }

        if (stopIdTrovato != null) {
            selectedStopId = stopIdTrovato;
            dropdownFermate.setText(nomeFermataTrovato, false);
            updateArriviList();
        }
    }

    private void positionButtonClick() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
            MapboxHelper.zoomToUserLocation(mapViewRef);
        else {
            ActivityCompat.requestPermissions(
                this,
                new String[]{ Manifest.permission.ACCESS_FINE_LOCATION },
                LOCATION_PERMISSION_REQUEST_CODE
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (mapViewRef != null) {
                    MapboxHelper.enableUserLocation(mapViewRef, false);
                    MapboxHelper.zoomToUserLocation(mapViewRef);
                }
            }
            else
                Toast.makeText(this, getString(R.string.locationPermissionDenied), Toast.LENGTH_SHORT).show();
        }
    }

    private void caricaEventiFiltrati() {
        LinearLayout container = findViewById(R.id.containerLavori);
        View wrapper = findViewById(R.id.lavoriSezioneWrapper);
        View emptyView = findViewById(R.id.emptyViewContainer);

        if (container == null || wrapper == null) return;

        container.removeAllViews();
        wrapper.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);

        if (EventData.listaEventiCompleta.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.emptyView)).setText(getString(R.string.loadingDataInProgress));
            ((ImageView) findViewById(R.id.emptyViewIcon)).setImageResource(R.drawable.ic_info);

            APIWorks apiworks = RetrofitManager.get().create(APIWorks.class);

            apiworks.getLavori().enqueue(new Callback<ArrayList<EventDescriptor>>() {
                @Override
                public void onResponse(Call<ArrayList<EventDescriptor>> call, Response<ArrayList<EventDescriptor>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        ArrayList<EventDescriptor> datiRaw = response.body();

                        int BATCH_SIZE = 50;
                        int totalBatches = (int) Math.ceil((double) datiRaw.size() / BATCH_SIZE);
                        AtomicInteger completedBatches = new AtomicInteger(0);

                        if (datiRaw.isEmpty()) {
                            EventData.listaEventiCompleta = datiRaw;
                            renderEventiFiltrati();
                            return;
                        }

                        for (int i = 0; i < datiRaw.size(); i += BATCH_SIZE) {
                            final int batchStart = i;
                            final int batchEnd = Math.min(i + BATCH_SIZE, datiRaw.size());

                            threadManager.submit(() -> {
                                for (int j = batchStart; j < batchEnd; j++) {
                                    EventDescriptor lavoro = datiRaw.get(j);
                                    lavoro.precalculate(LinesDetailActivity.this);
                                }

                                int completati = completedBatches.incrementAndGet();

                                if (completati == totalBatches) {
                                    runOnUiThread(() -> {
                                        EventData.listaEventiCompleta = datiRaw;
                                        renderEventiFiltrati();
                                    });
                                }
                            });
                        }
                    } else mostraErroreCaricamento();
                }

                @Override
                public void onFailure(Call<ArrayList<EventDescriptor>> call, Throwable t) {
                    mostraErroreCaricamento();
                }
            });

            return;
        }

        renderEventiFiltrati();
    }

    private void renderEventiFiltrati() {
        LinearLayout container = findViewById(R.id.containerLavori);
        View wrapper = findViewById(R.id.lavoriSezioneWrapper);
        View emptyView = findViewById(R.id.emptyViewContainer);

        if (container == null || wrapper == null) return;

        String searchTag = nomeLinea.matches("9[0-3]") ? "FILOBUS " + nomeLinea.trim() : nomeLinea.trim().toUpperCase();
        String savedLang = DataManager.getStringData(DataKeys.KEY_DEFAULT_LANGUAGE, "🇮🇹 Italiano");
        String langCode = savedLang.contains("English") ? "en" : (savedLang.contains("Spanish") ? "es" : "it");

        List<EventDescriptor> eventiTrovati = new ArrayList<>();

        for (EventDescriptor evento : EventData.listaEventiCompleta) {
            long now = System.currentTimeMillis();
            long limiteMassimo = now - 86400000L;
            long terminated = evento.getEndDateMillis();

            if (evento.getLines() == null || terminated < limiteMassimo) continue;

            for (String lineInEvent : evento.getLines()) {
                if (lineInEvent != null && lineInEvent.trim().toUpperCase().equals(searchTag)) {
                    eventiTrovati.add(evento);
                    break;
                }
            }
        }

        container.removeAllViews();

        List<View> cards = new ArrayList<>();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (EventDescriptor evento : eventiTrovati) {
            View card = inflater.inflate(R.layout.item_lavoro, container, false);
            boolean important = evento.getDetails() != null && evento.getDetails().contains("[LAVORO IMPORTANTE]");
            boolean event = evento.getDetails() != null && evento.getDetails().contains("[EVENTO]");
            String cleanDet = important ? evento.getDetails().replace("[LAVORO IMPORTANTE]", "").trim() : event ? evento.getDetails().replace("[EVENTO]", "").trim() : evento.getDetails();

            card.setTag(new Object[]{evento, cleanDet, langCode});
            cards.add(card);
        }

        boolean found = !cards.isEmpty();

        for (View card : cards) {
            Object[] tag = (Object[]) card.getTag();
            EventDescriptor evento = (EventDescriptor) tag[0];
            String cleanDet = (String) tag[1];
            String lang = (String) tag[2];
            card.setTag(null);

            ImageView icona = card.findViewById(R.id.iconEvent);
            if (icona != null) {
                icona.setImageResource(evento.getCardImageID());
                icona.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.text_primary)));
            }

            ImageView iconaLuogo = card.findViewById(R.id.iconLuogo);
            if (iconaLuogo != null) iconaLuogo.setVisibility(View.VISIBLE);

            TextView titolo = card.findViewById(R.id.txtTitle);
            TextView desc = card.findViewById(R.id.txtDescription);
            ImageView openCloseIcon = card.findViewById(R.id.open_close_descriprion);

            if (titolo != null) titolo.setText(evento.getTitle());
            if (desc != null) {
                desc.setText(cleanDet);
                desc.setVisibility(View.GONE);
            }
            if (openCloseIcon != null) openCloseIcon.setImageResource(R.drawable.ic_down);

            card.setOnClickListener(v -> {
                boolean isExpanded = desc.getVisibility() == View.VISIBLE;
                desc.setVisibility(isExpanded ? View.GONE : View.VISIBLE);
                openCloseIcon.animate().rotation(isExpanded ? -90f : 0f).setDuration(200).start();
                ActivityUtils.triggerFeedback(this);
            });

            TextView txtInizio = card.findViewById(R.id.txtStartDate);
            TextView txtFine = card.findViewById(R.id.txtEndDate);
            TextView companyTxt = card.findViewById(R.id.txtOperator);
            TextView roadsTxt = card.findViewById(R.id.txtRoute);

            if (txtInizio != null) txtInizio.setText(EventDescriptor.formattaData(evento.getStartDate()));
            if (txtFine != null)   txtFine.setText(EventDescriptor.formattaData(evento.getEndDate()));
            if (companyTxt != null) companyTxt.setText(evento.getCompany());
            if (roadsTxt != null)   roadsTxt.setText(evento.getRoads());

            ProgressBar pb = card.findViewById(R.id.progressBarDate);
            if (pb != null) {
                int perc = evento.calcolaPercentuale(evento.getStartDate(), evento.getEndDate());
                pb.setProgress(perc);
                pb.setProgressTintList(ColorStateList.valueOf(perc >= 100 ? Color.parseColor("#4CAF50") : Color.parseColor("#FD272D")));
            }

            Button btnTranslate = card.findViewById(R.id.btnTranslate);
            boolean showTranslate = !lang.equalsIgnoreCase("it") || DataManager.getBoolData(DataKeys.KEY_SHOW_TRANSLATE_BUTTON, false);
            btnTranslate.setVisibility(showTranslate ? View.VISIBLE : View.GONE);
            btnTranslate.setOnClickListener(v -> mostraBottomSheetTraduzione(evento, cleanDet, lang));

            ChipGroup chipGroup = card.findViewById(R.id.chipGroupLinee);
            if (chipGroup != null && evento.getLines() != null) {
                chipGroup.removeAllViews();
                for (String lineName : evento.getLines()) chipGroup.addView(createChip((lineName.contains("Filobus")) ? lineName.replace("Filobus", getString(R.string.filobusKey)) : lineName));
            }

            container.addView(card);
        }

        NetworkManager manager = new NetworkManager(this);
        foundAtLeastOne = found;
        wrapper.setVisibility(found ? View.VISIBLE : View.GONE);
        lavoriNested.setVisibility(found ? View.VISIBLE : View.GONE);
        emptyView.setVisibility(found ? View.GONE : View.VISIBLE);

        ((TextView) findViewById(R.id.emptyView)).setText(!manager.isConnected() ? getString(R.string.noInternetConnectionError) : getString(R.string.noWorksOnThisLine));
        ((ImageView) findViewById(R.id.emptyViewIcon)).setImageResource(!manager.isConnected() ? R.drawable.ic_no_wifi_connection : R.drawable.ic_info);

        aggiornaInfoSuperiori();
    }

    private String getCompanyName() {
        if (tipoDiLinea == null) return "";
        int firstSpace = tipoDiLinea.indexOf(" ");

        return (firstSpace > 0 ? tipoDiLinea.substring(0, firstSpace) : tipoDiLinea).trim();
    }

    private boolean isModificaOraria(EventDescriptor evento) {
        if (evento == null || evento.getTitle() == null || evento.getCompany() == null) return false;

        boolean titoloOk = evento.getTitle().toLowerCase(Locale.ROOT).contains("modifica oraria");
        String company = evento.getCompany().trim().toLowerCase(Locale.ROOT);
        String mine = getCompanyName().toLowerCase(Locale.ROOT);

        boolean compagniaOk = !mine.isEmpty() && (company.contains(mine) || mine.contains(company));
        return titoloOk && compagniaOk;
    }

    private void calcolaModificheOrarie() {
        workContainingTimetablesModifications = false;
        if (nomeLinea == null || EventData.listaEventiCompleta == null) return;

        String searchTag = nomeLinea.matches("9[0-3]") ? "FILOBUS " + nomeLinea.trim() : nomeLinea.trim().toUpperCase();

        for (EventDescriptor evento : EventData.listaEventiCompleta) {
            if (evento.getLines() == null) continue;
            if (!isAttivoOggi(evento)) continue;

            for (String lineInEvent : evento.getLines()) {
                if (lineInEvent != null && lineInEvent.trim().toUpperCase().equals(searchTag) && isModificaOraria(evento)) {
                    workContainingTimetablesModifications = true;
                    return;
                }
            }
        }
    }

    private boolean isAttivoOggi(EventDescriptor evento) {
        long start = evento.getStartDateMillis();
        long end = evento.getEndDateMillis();
        if (start <= 0 || end <= 0) return false;

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long inizioGiornata = cal.getTimeInMillis();
        long fineGiornata = inizioGiornata + 86400000L - 1;

        return start <= fineGiornata && end >= inizioGiornata;
    }

    private void mostraErroreCaricamento() {
        LinearLayout container = findViewById(R.id.containerLavori);
        NetworkManager manager = new NetworkManager(this);
        View wrapper = findViewById(R.id.lavoriSezioneWrapper);
        View emptyView = findViewById(R.id.emptyViewContainer);
        if (wrapper != null) wrapper.setVisibility(View.GONE);
        if (emptyView != null) emptyView.setVisibility(View.VISIBLE);

        ((TextView) findViewById(R.id.emptyView)).setText(!manager.isConnected() ? getString(R.string.noInternetConnectionError) : getString(R.string.noWorksOnThisLine));
        ((ImageView) findViewById(R.id.emptyViewIcon)).setImageResource(!manager.isConnected() ? R.drawable.ic_no_wifi_connection : R.drawable.ic_info);
        Toast.makeText(LinesDetailActivity.this, getString(R.string.connectionErrorBasic), Toast.LENGTH_SHORT).show();
    }

    private void mostraBottomSheetTraduzione(EventDescriptor evento, String cleanDet, String langCode) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this).inflate(R.layout.item_sheet_translated, null);

        ShimmerFrameLayout loadingLayout = sheetView.findViewById(R.id.loadingLayout);
        LinearLayout layoutDefault = sheetView.findViewById(R.id.layoutDefault);
        LinearLayout layoutTerms = sheetView.findViewById(R.id.layoutPrivacy);
        Button acceptTerms = sheetView.findViewById(R.id.btnContinue);
        Button cancelTerms = sheetView.findViewById(R.id.btnCancel);
        TextView downloadingText = sheetView.findViewById(R.id.textDownloading);
        boolean isAcceptingTerms = DataManager.getBoolData(DataKeys.KEY_DOWNLOAD_POLICIES, false);

        loadingLayout.startShimmer();
        bottomSheetDialog.setContentView(sheetView);
        bottomSheetDialog.show();

        if (isAcceptingTerms) {
            layoutTerms.setVisibility(View.GONE);
            layoutDefault.setVisibility(View.VISIBLE);
            downloadingText.setVisibility(View.GONE);
            translateStrings(this, sheetView, evento, cleanDet, langCode, loadingLayout);
        }
        else {
            layoutDefault.setVisibility(View.GONE);
            layoutTerms.setVisibility(View.VISIBLE);

            acceptTerms.setOnClickListener(v -> {
                layoutDefault.setVisibility(View.VISIBLE);
                layoutTerms.setVisibility(View.GONE);
                downloadingText.setVisibility(View.VISIBLE);
                DataManager.saveBoolData(DataKeys.KEY_DOWNLOAD_POLICIES, true);
                translateStrings(this, sheetView, evento, cleanDet, langCode, loadingLayout);
            });

            cancelTerms.setOnClickListener(v -> bottomSheetDialog.cancel());
        }
    }

    private boolean isLineaMetro() {return nomeLinea != null && nomeLinea.startsWith("M") && !nomeLinea.startsWith("MXP");}
    private boolean isMalpensaExpress() {return nomeLinea != null && nomeLinea.startsWith("MXP");}
    private boolean isLineaSuburbano() {return nomeLinea != null && nomeLinea.startsWith("S") && !isLineaTilo();}
    private boolean isLineaRegionale() {return nomeLinea != null && nomeLinea.startsWith("R") && !nomeLinea.startsWith("RE");}
    private boolean isLineaRegioExpress() {return nomeLinea != null && nomeLinea.startsWith("RE");}

    private boolean isLineaTilo() {
        ArrayList<String> tiloLines = new ArrayList<>(Arrays.asList("S10", "S20", "S30", "S40", "S50", "S90", "RE80"));
        boolean isValid = false;

        for(int i = 0; i < tiloLines.size(); i++){
            if (tiloLines.get(i).equalsIgnoreCase(nomeLinea)) isValid = true;
        }

        return nomeLinea != null && isValid;
    }

    private boolean isLineaTram() {return nomeLinea != null && tipoDiLinea.contains(getString(R.string.tramLinesScroll));}

    private void applyMetroLineColor(View card, int lineColor) {
        View lineTop = card.findViewById(R.id.lineTop);
        if (lineTop != null) lineTop.setBackgroundColor(lineColor);

        View lineBottom = card.findViewById(R.id.lineBottom);
        if (lineBottom != null) lineBottom.setBackgroundColor(lineColor);

        View dot = card.findViewById(R.id.dotInterchange);
        if (dot != null) {
            Drawable background = dot.getBackground();
            if (background instanceof GradientDrawable) {
                GradientDrawable gd = (GradientDrawable) background.mutate();
                float density = getResources().getDisplayMetrics().density;
                gd.setStroke((int) (3 * density), lineColor);
            }
        }
    }

    private void preloadInterscambi() {
        if (isFinishing() || isDestroyed() || executor.isShutdown()) return;

        try {
            executor.execute(() -> {
                String searchTag = nomeLinea.trim().toUpperCase();
                List<InterchangeInfo> interchanges;

                if (isLineaTram())
                    interchanges = InterchangesDB.getTramInterchanges(this);
                else if (tipoDiLinea.contains(getString(R.string.filobusKey)))
                    interchanges = InterchangesDB.getFilobusInterchanges(this);
                else if (isLineaMetro() || nomeLinea.equals("H"))
                    interchanges = InterchangesDB.getMetroInterchanges(this);
                else if (isLineaSuburbano())
                    interchanges = InterchangesDB.getSuburbanInterchanges();
                else if(isLineaTilo())
                    interchanges = InterchangesDB.getTILOInterchanges(this);
                else if(isLineaRegionale())
                    interchanges = InterchangesDB.getRegionalInterchanges(this);
                else if(isLineaRegioExpress())
                    interchanges = InterchangesDB.getRegioExpressInterchanges();
                else if (isMalpensaExpress())
                    interchanges = InterchangesDB.getMalpensaExpressInterchanges(this);
                else
                    interchanges = new ArrayList<>();

                Set<String> seenKeys = new LinkedHashSet<>();
                List<InterchangeInfo> matched = new ArrayList<>();

                for (InterchangeInfo info : interchanges) {
                    if (info.getLines() == null || info.getLines().length == 0) continue;

                    boolean match = false;
                    if (isLineaMetro() || nomeLinea.equals("H") || isLineaSuburbano() || isLineaRegionale() || isLineaRegioExpress() || isMalpensaExpress() || isLineaTilo() || isLineaTram() || tipoDiLinea.contains(getString(R.string.filobusKey))) {
                        String primaryLine = info.getLines()[0].trim().toUpperCase();
                        match = primaryLine.equals(searchTag);
                    }
                    else {
                        for (String line : info.getLines()) {
                            if (line.trim().toUpperCase().equals(searchTag)) {
                                match = true;
                                break;
                            }
                        }
                    }
                    if (!match) continue;

                    String compositeKey = info.getKey() + "|" + searchTag;
                    if (!seenKeys.contains(compositeKey)) {
                        seenKeys.add(compositeKey);
                        matched.add(info);
                    }
                }

                Set<String> branchSet = new LinkedHashSet<>();
                for (InterchangeInfo info : matched) {
                    String branch = info.getBranch();
                    if (branch != null && !branch.isEmpty() && !branch.equals("Main"))
                        branchSet.add(branch);
                }

                List<String> availableBranches = new ArrayList<>(branchSet);
                boolean hasMultipleBranches = !availableBranches.isEmpty();

                LinearLayout container = findViewById(R.id.containerInterscambi);
                prebuildAllBranchViews(matched, container, () -> {
                    if (selectedBranch == null && hasMultipleBranches)
                        selectedBranch = availableBranches.get(0);

                    Button btnBranch = findViewById(R.id.buttonSelectBranch);
                    if (btnBranch != null) {
                        btnBranch.setVisibility(hasMultipleBranches ? View.VISIBLE : View.GONE);
                        if (hasMultipleBranches) btnBranch.setText(selectedBranch);
                        btnBranch.setOnClickListener(v -> {
                            ActivityUtils.triggerFeedback(this);
                            showBranchDialog(availableBranches, matched);
                        });
                    }

                    interscambiPreloaded = true;

                    Chip chipInterscambi = findViewById(R.id.chipInterscambi);
                    if (chipInterscambi != null && chipInterscambi.isChecked())
                        mostraInterscambiCaricati(matched);
                });
            });
        }
        catch (RejectedExecutionException e) {
            Log.w("LinesDetailActivity", "Skipped preloadInterscambi: executor already shut down", e);
        }
    }

    private BottomSheetDialog activeBranchDialog;
    private void showBranchDialog(List<String> branches, List<InterchangeInfo> allMatched) {
        dismissActiveBranchDialog();

        BottomSheetDialog dialog = new BottomSheetDialog(this);

        activeBranchDialog = dialog;
        dialog.setOnDismissListener(d -> {
            if (activeBranchDialog == dialog) activeBranchDialog = null;
        });

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int px16 = (int)(16 * getResources().getDisplayMetrics().density);
        int px12 = (int)(12 * getResources().getDisplayMetrics().density);
        int px24 = (int)(24 * getResources().getDisplayMetrics().density);
        root.setPadding(px16, px24, px16, px24);

        TextView title = new TextView(this);
        title.setText(getString(R.string.selectBranch));
        title.setTextSize(18);
        title.setTypeface(getFontMainTypeface(), Typeface.BOLD);
        title.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.setMargins(0, 0, 0, px16);
        title.setLayoutParams(titleParams);
        root.addView(title);

        ChipGroup chipGroup = new ChipGroup(this);
        chipGroup.setSingleSelection(true);
        chipGroup.setChipSpacingHorizontal(px12);

        int lineColor = coloreLinea;
        int uncheckedBg = Color.BLACK;
        int uncheckedStroke = Color.GRAY;

        float strokeWidthDp = 1.5f;
        int strokeWidthPx = (int)(strokeWidthDp * getResources().getDisplayMetrics().density);

        chipGroup.setSelectionRequired(true);

        for (String branch : branches) {
            Chip chip = new Chip(this, null, com.google.android.material.R.attr.chipStyle);
            chip.setText(branch);
            chip.setCheckable(true);
            chip.setChecked(branch.equals(selectedBranch));
            chip.setTypeface(getInterTypeface(), Typeface.BOLD);
            title.setTypeface(getFontMainTypeface(), Typeface.BOLD);

            ColorStateList bgStates = new ColorStateList(
                new int[][]{
                    new int[]{ android.R.attr.state_checked },
                    new int[]{ -android.R.attr.state_checked }
                },
                new int[]{ lineColor, uncheckedBg }
            );
            chip.setChipBackgroundColor(bgStates);

            ColorStateList strokeStates = new ColorStateList(
                new int[][]{
                    new int[]{ android.R.attr.state_checked },
                    new int[]{ -android.R.attr.state_checked }
                },
                new int[]{ lineColor, uncheckedStroke }
            );
            chip.setChipStrokeColor(strokeStates);
            chip.setChipStrokeWidth(strokeWidthPx);

            ColorStateList textStates = new ColorStateList(
                new int[][]{
                    new int[]{ android.R.attr.state_checked },
                    new int[]{ -android.R.attr.state_checked }
                },
                new int[]{ Color.WHITE, Color.WHITE }
            );
            chip.setTextColor(textStates);

            float density = getResources().getDisplayMetrics().density;
            int heightPx = (int)(36 * density);
            chip.setChipMinHeight(heightPx);
            chip.setMinHeight(heightPx);
            chip.setChipStartPadding(px12);
            chip.setChipEndPadding(px12);

            chip.setChecked(branch.equals(selectedBranch));
            chip.setOnClickListener(v -> {
                ActivityUtils.triggerFeedback(this);
                if (branch.equals(selectedBranch)) dialog.dismiss();
            });

            chipGroup.addView(chip);
        }

        root.addView(chipGroup);

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            int idx = group.indexOfChild(group.findViewById(checkedId));
            selectedBranch = branches.get(idx);

            Button btnBranch = findViewById(R.id.buttonSelectBranch);
            if (btnBranch != null) btnBranch.setText(selectedBranch);

            applyBranchFromCache(findViewById(R.id.containerInterscambi), allMatched);
            if (ultimeStazioniDisegnate != null) {
                aggiornaTestoDirezione(ultimeStazioniDisegnate);
            }
            dialog.dismiss();
        });

        dialog.setContentView(root);
        dialog.show();
    }

    private void dismissActiveBranchDialog() {
        if (activeBranchDialog != null && activeBranchDialog.isShowing()) activeBranchDialog.dismiss();
        activeBranchDialog = null;
    }

    private final Map<String, List<View>> branchViewCache = new LinkedHashMap<>();
    private void prebuildAllBranchViews(List<InterchangeInfo> allMatched, LinearLayout container, Runnable onComplete) {
        executor.execute(() -> {
            Map<String, List<InterchangeInfo>> branchMap = new LinkedHashMap<>();
            List<InterchangeInfo> mainItems = new ArrayList<>();

            for (InterchangeInfo info : allMatched) {
                if ("Main".equals(info.getBranch())) mainItems.add(info);
                else branchMap.computeIfAbsent(info.getBranch(), k -> new ArrayList<>()).add(info);
            }

            Collections.sort(mainItems, (a, b) -> Integer.compare(a.getLineOrder(), b.getLineOrder()));
            for (List<InterchangeInfo> list : branchMap.values())
                Collections.sort(list, (a, b) -> Integer.compare(a.getLineOrder(), b.getLineOrder()));

            int lineColor = ContextCompat.getColor(this, StationDB.getLineColor(this, nomeLinea));
            LayoutInflater inflater = LayoutInflater.from(this);

            Map<String, List<View>> cache = new LinkedHashMap<>();

            List<View> mainViews = buildViewsForList(mainItems, inflater, container, lineColor);
            cache.put("Main", mainViews);

            for (Map.Entry<String, List<InterchangeInfo>> entry : branchMap.entrySet()) {
                List<InterchangeInfo> combined = new ArrayList<>();
                String branchName = entry.getKey();

                if (branchName.equals("P.Za Abbiategrasso") || branchName.equals("Assago Milanofiori Forum")) {
                    combined.addAll(mainItems);
                    combined.addAll(entry.getValue());
                }
                else {
                    combined.addAll(entry.getValue());
                    combined.addAll(mainItems);
                }

                List<View> views = buildViewsForList(combined, inflater, container, lineColor);
                cache.put(entry.getKey(), views);
            }

            runOnUiThread(() -> {
                branchViewCache.putAll(cache);
                onComplete.run();
            });
        });
    }

    private List<View> buildViewsForList(List<InterchangeInfo> items, LayoutInflater inflater, LinearLayout container, int lineColor) {
        List<View> views = new ArrayList<>();

        for (InterchangeInfo evento : items) {
            View card = inflater.inflate(
                R.layout.item_interchange,
                container,
                false
            );

            ImageView icona = card.findViewById(R.id.iconTransport);
            if (icona != null) icona.setImageResource(evento.getCardImageID());

            TextView titolo = card.findViewById(R.id.txtTitle);
            if (titolo != null) titolo.setText(evento.getKey().toUpperCase());

            ChipGroup chipGroup = card.findViewById(R.id.chipGroupLinee);
            if (chipGroup != null && evento.getLines() != null) {
                chipGroup.removeAllViews();
                for (String lineName : evento.getLines()) {
                    if (!lineName.equalsIgnoreCase(nomeLinea))
                        chipGroup.addView(createChip(lineName));
                }
            }

            TextView emptyInterchanges = card.findViewById(R.id.noInterchangesTxt);
            ImageView iconTransport = card.findViewById(R.id.iconTransport);
            if (chipGroup != null && chipGroup.getChildCount() == 0 && emptyInterchanges != null) {
                emptyInterchanges.setVisibility(View.VISIBLE);
                iconTransport.setImageResource(R.drawable.ic_no_interchanges);
            }

            applyMetroLineColor(card, lineColor);
            views.add(card);
        }

        if (!views.isEmpty()) {
            View lineTop = views.get(0).findViewById(R.id.lineTop);
            View lineBottom = views.get(views.size() - 1).findViewById(R.id.lineBottom);

            if (lineTop != null) lineTop.setVisibility(View.INVISIBLE);
            if (lineBottom != null) lineBottom.setVisibility(View.INVISIBLE);
        }

        return views;
    }

    private void applyBranchFromCache(LinearLayout container, List<InterchangeInfo> allMatched) {
        String key = (selectedBranch != null) ? selectedBranch : "Main";
        List<View> views = branchViewCache.get(key);

        if (views == null || views.isEmpty()) return;

        container.removeAllViews();
        for (View v : views) {
            if (v.getParent() != null)
                ((ViewGroup) v.getParent()).removeView(v);

            container.addView(v);
        }
    }

    private void caricaInterscambiLinee() {
        if (interscambiPreloaded) {
            mostraInterscambiCaricati(null);
            return;
        }

        if (interscambiWrapper != null) interscambiWrapper.setVisibility(View.VISIBLE);
        if (interscambiNested != null) interscambiNested.setVisibility(View.GONE);
        if (interscambiLoadingState != null) interscambiLoadingState.setVisibility(View.VISIBLE);

        Button btnBranch = findViewById(R.id.buttonSelectBranch);
        if (btnBranch != null) btnBranch.setVisibility(View.GONE);

        findViewById(R.id.emptyViewContainer).setVisibility(View.GONE);
    }

    private void mostraInterscambiCaricati(List<InterchangeInfo> allMatched) {
        if (interscambiLoadingState != null) interscambiLoadingState.setVisibility(View.GONE);

        LinearLayout container = findViewById(R.id.containerInterscambi);
        boolean hasChildren = container != null && container.getChildCount() > 0;

        if (!hasChildren) {
            if (allMatched != null)
                applyBranchFromCache(container, allMatched);
            else if (interscambiPreloaded && !branchViewCache.isEmpty()) {
                String key = (selectedBranch != null) ? selectedBranch : "Main";
                List<View> cachedViews = branchViewCache.get(key);

                if (cachedViews != null && !cachedViews.isEmpty() && container != null) {
                    container.removeAllViews();

                    for (View v : cachedViews) {
                        if (v.getParent() != null) ((ViewGroup) v.getParent()).removeView(v);
                        container.addView(v);
                    }
                }
            }
        }

        hasChildren = container != null && container.getChildCount() > 0;

        if (interscambiWrapper != null) interscambiWrapper.setVisibility(View.VISIBLE);
        if (interscambiNested != null) interscambiNested.setVisibility(hasChildren ? View.VISIBLE : View.GONE);

        View emptyViewContainer = findViewById(R.id.emptyViewContainer);
        TextView emptyView = findViewById(R.id.emptyView);

        if (emptyViewContainer != null) emptyViewContainer.setVisibility(hasChildren ? View.GONE : View.VISIBLE);
        if (emptyView != null) emptyView.setText(getString(R.string.noInterchanges));
    }

    private void caricaFermateInterscambio() {
        LinearLayout layoutDetInterscambio = findViewById(R.id.layoutDetInterscambio);
        TextView detInterscambio = findViewById(R.id.detInterscambio);
        TextView detAttesa = findViewById(R.id.detAttesa);
        TextView txtInterscambio = findViewById(R.id.txtInterscambio);
        TextView txtMinutes = findViewById(R.id.txtMinutes);
        ChipGroup chipGroupLinee = findViewById(R.id.chipGroupLinee);
        ImageView iconInterchange = findViewById(R.id.iconInterscambio);

        layoutDetInterscambio.setVisibility(View.VISIBLE);
        detAttesa.setVisibility(View.GONE);
        txtInterscambio.setVisibility(View.VISIBLE);
        txtMinutes.setVisibility(View.GONE);
        chipGroupLinee.setVisibility(View.VISIBLE);

        for (InterchangeInfo info : StationDB.getBusInterchanges()) {
            if (info == null || info.getLinesToShow() == null) continue;

            String searchTag = nomeLinea.trim().toUpperCase();
            boolean matchFound = false;

            for (String lineInEvent : info.getLinesToShow()) {
                if (lineInEvent != null) {
                    if (lineInEvent.trim().toUpperCase().equals(searchTag)) {
                        matchFound = true;
                        break;
                    }
                }
            }

            if (matchFound) {
                if (info.getLines() != null) {
                    detInterscambio.setText(info.getKey());
                    chipGroupLinee.removeAllViews();
                    iconInterchange.setImageResource(info.getCardImageID());

                    for (String lineName : info.getLines()) {chipGroupLinee.addView(createChip(lineName));}
                }
            }
        }
        if (detInterscambio.getText().toString().isEmpty()) {
            detInterscambio.setTypeface(detInterscambio.getTypeface(), Typeface.NORMAL);
            layoutDetInterscambio.setVisibility(View.GONE);
            findViewById(R.id.layoutNoInterchanges).setVisibility(View.VISIBLE);
            findViewById(R.id.viewChipGroup).setVisibility(View.GONE);
        }
    }

    private Chip createChip(String name) {
        /// This method is a refactor one, helps handling the intense Chip creation process to the CPU.
        /// @PARAMETERS
        /// String name is the name of the line to display.

        Chip chip = new Chip(this, null, com.google.android.material.R.attr.chipStyle);
        chip.setEnsureMinTouchTargetSize(false);
        chip.setText(name);

        ShapeAppearanceModel cornerRadius = chip.getShapeAppearanceModel().toBuilder().setAllCornerSizes(10f).build();
        chip.setShapeAppearanceModel(cornerRadius);

        float density = getResources().getDisplayMetrics().density;
        int heightPx = (int) (26 * density);

        if(name.contains(getString(R.string.filobusKey)) || name.matches("9[0-3]")){
            chip.setChipIcon(ContextCompat.getDrawable(this, R.drawable.ic_bolt));
            chip.setChipIconTint(ColorStateList.valueOf(Color.WHITE));
            chip.setIconStartPadding(10);
        }
        else if(name.contains("N")){
            chip.setChipIcon(ContextCompat.getDrawable(this, R.drawable.ic_dark));
            chip.setChipIconTint(ColorStateList.valueOf(Color.WHITE));
            chip.setIconStartPadding(10);
        }

        chip.setChipMinHeight(heightPx);
        chip.setMinHeight(heightPx);
        chip.setChipStartPadding(0f);
        chip.setChipEndPadding(0f);
        chip.setTextStartPadding(15f);
        chip.setTextEndPadding(15f);
        chip.setChipStrokeWidth(0f);
        chip.setTextSize(13f);
        chip.setTypeface(getInterTypeface(), Typeface.BOLD);

        int colore = ContextCompat.getColor(this, StationDB.getLineColor(this, name));
        chip.setChipBackgroundColor(ColorStateList.valueOf(colore));
        chip.setTextColor((name.equalsIgnoreCase(getString(R.string.monumentKey))) ? ContextCompat.getColor(this, R.color.Black) : ContextCompat.getColor(this, R.color.White));
        chip.setCloseIconVisible(false);
        chip.setClickable(false);
        chip.setCheckable(false);
        chip.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        chip.setGravity(Gravity.CENTER);
        chip.setEnsureMinTouchTargetSize(false);
        return chip;
    }

    private Typeface getInterTypeface() {
        Typeface typeface = cachedInterTypeface;

        if(typeface == null){
            typeface = ResourcesCompat.getFont(this, R.font.inter);
            cachedInterTypeface = typeface;
        }

        return typeface;
    }

    private Typeface getFontMainTypeface() {
        Typeface typeface = cachedFontMainTypeface;

        if(typeface == null){
            typeface = ResourcesCompat.getFont(this, R.font.font_main);
            cachedFontMainTypeface = typeface;
        }

        return typeface;
    }

    private void aggiornaInfoSuperiori() {
        TextView tvDirezioni = findViewById(R.id.detDirezioni);
        TextView tvAttesa = findViewById(R.id.detAttesa);
        TextView tvLavori = findViewById(R.id.detLavori);

        tvDirezioni.setText(getCapolinea(this, nomeLinea));

        Log.d("LINEA", nomeLinea);

        if (nomeLinea.startsWith("M") || nomeLinea.startsWith("S") || nomeLinea.equalsIgnoreCase("H") || nomeLinea.equalsIgnoreCase("RE80") || nomeLinea.startsWith("RE") || nomeLinea.startsWith("R") || (nomeLinea.startsWith("9") && !tipoDiLinea.contains(getString(R.string.tramLinesScroll))))
            tvAttesa.setText(getFrequenza(nomeLinea));
        else if(tipoDiLinea.contains(getString(R.string.tramLinesScroll)))
            tvAttesa.setText("5-20 min.");
        else
            tvAttesa.setText(getString(R.string.variableFrequency));

        int numeroLavoriProgrammati = 0, numeroLavoriAttuali = 0, numeroLavori = 0;
        String searchTag = (nomeLinea.matches("9[0-3]")) ? ("FILOBUS " + nomeLinea.trim()) : nomeLinea.trim();

        for (EventDescriptor event : EventData.listaEventiCompleta) {
            long start = event.getStartDateMillis();
            long end = event.getEndDateMillis();
            long oggi = System.currentTimeMillis();
            long startP = event.getStartDateMillis();

            for (String line : event.getLines()) {
                if (line.equalsIgnoreCase(searchTag)) {
                    numeroLavori++;

                    if(start > 0 && end > 0 && oggi >= start && oggi <= end) numeroLavoriAttuali++;
                    else if(startP > 0 && oggi < startP) numeroLavoriProgrammati++;

                    break;
                }
            }
        }

        tvLavori.setText((numeroLavori > 0) ? String.format("%s %s,\n%s %s.", numeroLavoriAttuali, (numeroLavoriAttuali == 1 ?  ContextCompat.getString(this, R.string.currentWorksSingularTitle)  : ContextCompat.getString(this, R.string.currentWorksTitle)), numeroLavoriProgrammati, (numeroLavoriProgrammati == 1 ? ContextCompat.getString(this, R.string.scheduledWorksSingularTitle) : ContextCompat.getString(this, R.string.scheduledWorksTitle))) : ContextCompat.getString(this, R.string.fallbackNoWorks));
        
        View.OnClickListener gestoreLavoriListener = v -> {
            Chip chipLavori = findViewById(R.id.chipLavoriInCorso);

            ActivityUtils.triggerFeedback(this);
            chipLavori.setChecked(true);
            dismissActiveBranchDialog();

            findViewById(R.id.mapCard).setVisibility(View.GONE);
            findViewById(R.id.containerLavori).setVisibility(View.VISIBLE);
            findViewById(R.id.containerInterscambi).setVisibility(View.GONE);

            interscambiWrapper.setVisibility(View.GONE);
            interscambiNested.setVisibility(View.GONE);
            arriviWrapper.setVisibility(View.GONE);
            arriviNested.setVisibility(View.GONE);

            caricaEventiFiltrati();
            updateChipGroupSizes(detActionGroup);
        };

        findViewById(R.id.iconLavori).setOnClickListener(gestoreLavoriListener);
        tvLavori.setOnClickListener(gestoreLavoriListener);
    }

    public void fetchDeviations(VariablesDescriptor cdnData) {
        if (cdnData == null) return;
        String[] lineeDeviate = cdnData.getLinesDeviation();
        String[] linkLinee = cdnData.getLinesDeviationLinks();
        String[] gtfsSupportedLines = cdnData.getSupportedGTFSLines();
        String[] suburbanInterruptions = cdnData.getSuburbanWithInterruptions();
        String[] suburbanLinks = cdnData.getSuburbanInterruptionLinks();
        String[] regionalDeviations = cdnData.getRegionalLinesDeviations();
        String[] regionalDeviationsLinks = cdnData.getRegionalLinesDeviationsLinks();
        String[] linesSuspended = cdnData.getlineeSospeseInteramente();
        String[] lineeSostituiteBus = cdnData.getlineeSostituiteBus();
        String[] lineeConRallentamenti = cdnData.getlinesWithSlowdowns();
        String[] lineeConOrariImprecisi = cdnData.getorariTramImprecisi();
        String[] linesMultipleRoutes = {"z301", "z321", "z322", "z323", "z509", "z515", "z555", "z619", "z647"};

        LinearLayout deviazioneLinea = findViewById(R.id.deviazioneLinea);
        LinearLayout lineaRallentata = findViewById(R.id.lineaRallentata);
        LinearLayout lineaSospesa = findViewById(R.id.lineaInterrotta);
        LinearLayout orariImprecisi = findViewById(R.id.orariImprecisi);
        LinearLayout lineaFullBus = findViewById(R.id.lineaFullBus);
        LinearLayout busMultipleRoutes = findViewById(R.id.busMultipleRoutes);

        ImageView mapDeviationBtn = findViewById(R.id.mapDeviationBtn);
        ImageView lineSuspendedInfoBtn = findViewById(R.id.infoLineClosed);
        ImageView infoLineBusesBtn = findViewById(R.id.infoLineBusesBtn);
        ImageView busMultipleRoutesBtn = findViewById(R.id.busMultipleRoutesBtn);
        ImageView infoSlowdownsBtn = findViewById(R.id.infoSlowdowns);
        ImageView infoArrivalBtn = findViewById(R.id.infoArrivalBtn);

        for(String linea: lineeSostituiteBus) {if(linea.equals(nomeLinea)) lineaFullBus.setVisibility(View.VISIBLE);}
        lineaFullBus.setOnClickListener(v -> DialogHelper.createDefaultDialog(this, getString(R.string.busPopUpTitle), getString(R.string.busPopUpDeps)));
        infoLineBusesBtn.setOnClickListener(v -> DialogHelper.createDefaultDialog(this, getString(R.string.busPopUpTitle), getString(R.string.busPopUpDeps)));

        //*ELABORATE DATAS
        /// In this section of the code, we elaborate the CDN response data to apply it on the Activity.

        //? LINE DEVIATIONS
        int i = 0;
        for (String linea : lineeDeviate) {
            if (linea.equals(nomeLinea)) {
                String lineLink = linkLinee[i];
                deviazioneLinea.setVisibility(View.VISIBLE);
                deviazioneLinea.setOnClickListener(v -> ActivityUtils.openURLWithTabBuilder(this, getSupportFragmentManager(), lineLink));
                mapDeviationBtn.setVisibility(lineLink.equalsIgnoreCase("null") ? View.GONE : View.VISIBLE);
                mapDeviationBtn.setOnClickListener(v -> ActivityUtils.openURLWithTabBuilder(this, getSupportFragmentManager(), lineLink));
            }
            i++;
        }

        //? LINE SUSPENDED
        for (int b = 0; b < linesSuspended.length; b++) {
            if (linesSuspended[b].equalsIgnoreCase(nomeLinea)) {
                lineaSospesa.setVisibility(View.VISIBLE);
                lineSuspendedInfoBtn.setOnClickListener(v -> DialogHelper.createDefaultDialog(this, getString(R.string.lineSuspendedPopUpTitle), getString(R.string.lineSuspendedPopUpDeps)));
                lineaSospesa.setOnClickListener(v -> DialogHelper.createDefaultDialog(this, getString(R.string.lineSuspendedPopUpTitle), getString(R.string.lineSuspendedPopUpDeps)));
            }
        }

        //? LINE SLOWDOWNS
        for(int c = 0; c < lineeConRallentamenti.length; c++) {
            if(lineeConRallentamenti[c].equalsIgnoreCase(nomeLinea)) {
                lineaRallentata.setVisibility(View.VISIBLE);
                infoSlowdownsBtn.setOnClickListener(v -> DialogHelper.createDefaultDialog(this, getString(R.string.lineSlowdownPopUpTitle), getString(R.string.lineSlowdownPopUpDeps)));
                lineaRallentata.setOnClickListener(v -> DialogHelper.createDefaultDialog(this, getString(R.string.lineSlowdownPopUpTitle), getString(R.string.lineSlowdownPopUpDeps)));
            }
        }

        //? LINE TIMETABLES
        for (int b = 0; b < lineeConOrariImprecisi.length; b++) {
            if (lineeConOrariImprecisi[b].equalsIgnoreCase(nomeLinea)) {
                orariImprecisi.setVisibility(View.VISIBLE);
                orariImprecisi.setOnClickListener(v -> DialogHelper.createDefaultDialog(this, getString(R.string.timetablePopUpTitle), getString(R.string.timetablePopUpDeps)));
                infoArrivalBtn.setOnClickListener(v -> DialogHelper.createDefaultDialog(this, getString(R.string.timetablePopUpTitle), getString(R.string.timetablePopUpDeps)));
            }
        }

        //*MODIFICHE CIRCOLAZIONE
        /// Le linee Suburbane e Regionali hanno lavori di modifiche della circolazione, in questa sezione mostriamo questa info.
        LinearLayout interruzioneTratta = findViewById(R.id.interruzioneTratta);
        ImageView mapTrackBtn = findViewById(R.id.mapTrackBtn);

        /// Linee Suburbane
        for (int j = 0; j < suburbanInterruptions.length; j++) {
            int finalJ = j;

            if (suburbanInterruptions[j].equalsIgnoreCase(nomeLinea)) {
                interruzioneTratta.setVisibility(View.VISIBLE);
                mapTrackBtn.setOnClickListener(v -> ActivityUtils.openURLWithTabBuilder(this, getSupportFragmentManager(), suburbanLinks[finalJ]));
                interruzioneTratta.setOnClickListener(v -> ActivityUtils.openURLWithTabBuilder(this, getSupportFragmentManager(), suburbanLinks[finalJ]));
            }
        }

        /// Linee Regionali
        for (int a = 0; a < regionalDeviations.length; a++) {
            int finalA = a;

            if (regionalDeviations[a].equalsIgnoreCase(nomeLinea)) {
                interruzioneTratta.setVisibility(View.VISIBLE);
                mapTrackBtn.setOnClickListener(v -> ActivityUtils.openURLWithTabBuilder(this, getSupportFragmentManager(), regionalDeviationsLinks[finalA]));
                interruzioneTratta.setOnClickListener(v -> ActivityUtils.openURLWithTabBuilder(this, getSupportFragmentManager(), regionalDeviationsLinks[finalA]));
            }
        }

        /// Linee Bus con più direzioni
        for (String line : linesMultipleRoutes){
            if(line.equals(nomeLinea)){
                busMultipleRoutes.setVisibility(View.VISIBLE);
                busMultipleRoutesBtn.setOnClickListener(v -> DialogHelper.createDefaultDialog(this, getString(R.string.busPiuDirezioniTitleDialog), getString(R.string.busPiuDirezioniDesc)));
                busMultipleRoutes.setOnClickListener(v -> DialogHelper.createDefaultDialog(this, getString(R.string.busPiuDirezioniTitleDialog), getString(R.string.busPiuDirezioniDesc)));
            }
        }

        if (Arrays.stream(gtfsSupportedLines).anyMatch(nomeLinea::equals) && !isLineaTram()) {
            findViewById(R.id.chipArrivi).setVisibility(View.VISIBLE);
            updateChipGroupSizes(detActionGroup);
            loadGTFSData();
        }
        else
            findViewById(R.id.chipArrivi).setVisibility(View.GONE);
    }

    private boolean isDarkMode() {
        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
    }

    public static String getCapolinea(@NotNull Context context, String linea) {
        if (linea == null) return context.getString(R.string.directionsNotAvailable);

        switch (linea.toUpperCase().trim()) {
            case "M1": return "Sesto 1° Maggio FS - Rho Fiera / Bisceglie";
            case "M2": return "Assago Forum / Abbiategrasso - Gessate / Cologno";
            case "M3": return "San Donato - Comasina";
            case "M4": return "San Cristoforo - Linate Aeroporto";
            case "M5": return "San Siro Stadio - Bignami";

            case "H": return "Cascina Gobba - Ospedale S. Raffaele";

            case "S1": return "Saronno - Lodi";
            case "S2": return "Mariano Comense - Milano Rogoredo";
            case "S3": return "Saronno - Milano Cadorna";
            case "S4": return "Camnago Lentate - Milano Cadorna";
            case "S5": return "Varese - Treviglio";
            case "S6": return "Novara - Pioltello-Limito / Treviglio";
            case "S7": return "Lecco - Milano Porta Garibaldi";
            case "S8": return "Lecco - Carnate - Milano Porta Garibaldi";
            case "S9": return "Saronno - Albairate Vermezzo";
            case "S11": return "Rho - Como S. Giovanni";
            case "S12": return "Melegnano - Milano Bovisa";
            case "S13": return "Garbagnate Milanese - Pavia";
            case "S19": return "Albairate Vermezzo - Milano Rogoredo";
            case "S31": return "Brescia - Iseo";

            case "R1": return "Bergamo - Brescia";
            case "R2": return "Bergamo - Treviglio";
            case "R3": return "Brescia - Iseo - Breno";
            case "R4": return "Brescia - Treviglio - Milano";
            case "R5": return "Brescia - Cremona";
            case "R6": return "Cremona - Treviglio";
            case "R7": return "Lecco - Bergamo";
            case "R8": return "Brescia - Piadena - Parma";
            case "R9": return "Rovato - Bornato - Iseo";
            case "R11": return "Colico - Chiavenna";
            case "R12": return "Sondrio - Tirano";
            case "R13": return "Lecco - Colico - Sondrio";
            case "R14": return "Bergamo - Carnate - Milano";
            case "R15": return "Seregno - Carnate Usmate";
            case "R16": return "Asso - Milano";
            case "R17": return "Como - Saronno - Milano";
            case "R18": return "Como - Molteno - Lecco";
            case "R21": return "Luino - Gallarate - Milano";
            case "R22": return "Varese - Saronno - Milano";
            case "R23": return "Domodossola - Gallarate - Milano";
            case "R24": return "Laveno - Sesto Calende";
            case "R25": return "Novara - Mortara";
            case "R27": return "Novara - Saronno - Milano";
            case "R31": return "Mortara - Milano";
            case "R32": return "Mortara - Alessandria";
            case "R33": return "Pavia - Voghera";
            case "R34": return "Stradella - Pavia - Milano";
            case "R35": return "Pavia - Torreberetti - Alessandria";
            case "R36": return "Pavia - Mortara - Vercelli";
            case "R37": return "Pavia - Codogno";
            case "R38": return "Piacenza - Lodi - Milano";
            case "R39": return "Codogno - Cremona";
            case "R40": return "Cremona - Mantova";
            case "R41": return "Voghera - Piacenza";

            case "RE1": return "Laveno - Saronno - Milano";
            case "RE2": return "Milano - Bergamo";
            case "RE3": return "Brescia - Iseo - Edolo";
            case "RE4": return "Domodossola - Milano";
            case "RE5": return "Porto Ceresio - Varese - Milano";
            case "RE6": return "Verona - Brescia - Milano";
            case "RE7": return "Como - Saronno - Milano";
            case "RE8": return "Tirano - Lecco - Milano";
            case "RE11": return "Mantova - Codogno - Milano";
            case "RE13": return "Asti/Arquata - Pavia - Milano";

            case "MXP1": return "Gallarate - Malpensa T2 - Milano Centrale";
            case "MXP2": return "Malpensa T2 - Milano Cadorna";
            case "S10": return "Airolo / Biasca - Como";
            case "S20": return "Castione Arbedo - Locarno";
            case "S30": return "Bellinzona / Cadenazzo - Gallarate";
            case "S40": return "Como - Varese";
            case "S50": return "Airolo / Biasca - Malpensa Aeroporto T2";
            case "S90": return "Bellinzona - Mendrisio";
            case "RE80": return "Locarno - Milano Centrale";

            case "1": return "Roserio (Ospedale Sacco) - Greco";
            case "2": return "P.Le Negrelli - P.Za Bausan";
            case "3": return "Duomo M1 M3 - Gratosoglio";
            case "4": return "Cairoli M1 - Niguarda (Parco Nord)";
            case "5": return "Niguarda Ospedale - Ortica";
            case "7": return "P.Le Lagosta - Q.Re Adriano";
            case "9": return "Centrale FS M2 M3 - P.Ta Genova M2";
            case "10": return "P.Za XXIV Maggio - V.Le Lunigiana";
            case "12": return "V.Le Molise - Roserio (Ospedale Sacco)";
            case "14": return "Lorenteggio - Cimitero Maggiore";
            case "15": return "Duomo M1 M3 - Rozzano (Via G. Rossa)";
            case "16": return "Stadio San Siro M5 - Via Monte Velino";
            case "19": return "P.Za Castelli - Lambrate FS M2";
            case "24": return "P.Za Fontana - Vigentino";
            case "27": return "V.Le Ungheria - P.Za Fontana";
            case "31": return "Bicocca M5 - Cinisello (1° Maggio)";
            case "33": return "P.Le Lagosta - Rimembranze di Lambrate";

            case "90": return String.format("%s (Lotto M1 M5 - Lodi M3)", context.getString(R.string.circolareDestraDesc));
            case "91": return String.format("%s (Lodi M3 - Lotto M1 M5)", context.getString(R.string.circolareSinistraDesc));
            case "92": return "Via Varè (Bovisa FN) - Lodi M3";
            case "93": return "V.Le Omero - Lambrate FS";

            case "Z601": return "Legnano - Molino Dorino M1";
            case "Z602": return "Legnano - Milano Cadorna";
            case "Z603": return "Nerviano/S.Vittore - Milano Cadorna";
            case "Z6C3": return "San Vittore Olona - Cerro Maggiore - Milano Cadorna";
            case "Z606": return "Cerro Maggiore - Rho";
            case "Z611": return "Legnano - Canegrate - Parabiago";
            case "Z612": return "Legnano - Lainate - Arese (Il CENTRO)";
            case "Z616": return "Pregnana Milanese - Rho FS";
            case "Z617": return "Origgio / Lainate - Molino Dorino M1";
            case "Z618": return "Rho FS - Pogliano M. - Vanzago";
            case "Z619": return "Lainate - Plesso IST Maggiolini";
            case "Z620": return "Magenta - Molino Dorino M1";
            case "Z621": return "Cuggiono - Ossona - Molino Dorino M1";
            case "Z622": return "Cuggiono - Ossona - Cornaredo";
            case "Z625": return "Busto Arsizio - Busto Garolfo";
            case "Z627": return "Castano Primo - Legnano";
            case "Z636": return "Nosate - Legnano";
            case "Z641": return "Castano Primo - Magenta FS";
            case "Z642": return "Magenta - Legnano";
            case "Z643": return "Vittuone - Parabiago - Villa Cortese";
            case "Z644": return "Arconate - Parabiago";
            case "Z646": return "Castano Primo - Magenta FS";
            case "Z647": return "Cornaredo - Castano Primo";
            case "Z649": return "Busto Garolfo - Molino Dorino M1";

            case "Z301": return "Milano Lampugnano M1 - Sesto FS M1 - Bergamo";
            case "Z304": return "Cologno Nord M2 - Brugherio";
            case "Z305": return "Cologno Nord M2 - Carugate - Villa Fiorita M2";
            case "Z307": return "Cologno Nord M2 - Vimercate";
            case "Z309": return "Cassano D'Adda FS - Trezzo sull'Adda";
            case "Z310": return "Gessate M2 - Trezzo sull'Adda";
            case "Z311": return "Gessate M2 - Vaprio d'Adda";
            case "Z312": return "Gessate M2 - Vimercate";
            case "Z313": return "Gessate M2 - Paderno D'Adda FS";
            case "Z314": return "Gessate M2 - Monza FS";
            case "Z315": return "Gorgonzola M2 - Vimercate";
            case "Z317": return "Vimercate - Arcore FS - Correzzana";
            case "Z318": return "Vimercate - Carnate - Usmate";
            case "Z319": return "Arcore FS - Vimercate - Carnate FS";
            case "Z321": return "Monza FS - Vimercate - Porto d’Adda";
            case "Z322": return "Cologno Nord M2 - Vimercate - Porto d'Adda";
            case "Z323": return "Cologno Nord M2 - Vimercate";

            case "Z501": return "Milano Famagosta - Binasco";
            case "Z509": return "Motta Visconti - Milano Famagosta";
            case "Z510": return "Milano Famagosta - Lacchiarella - Giussano";
            case "Z515": return "Milano Famagosta - Zibido";
            case "Z516": return "Milano Famagosta - Rosate - Besate";

            case "Z551": return "Abbiategrasso - Bisceglie M1";
            case "Z552": return "Abbiategrasso - S. Stefano Ticino";
            case "Z553": return "Abbiategrasso - Rosate - Milano Romolo M2";
            case "Z554": return "Albairate - Albairate Vermezzo FS - Bubbiano";
            case "Z555": return "Abbiategrasso - Binasco/Rosate";
            case "Z556": return "Abbiategrasso FS - Motta Visconti";
            case "Z557": return "Gaggiano (De Gasperi) - Gaggiano FS - San Vito";
            case "Z559": return "Abbiategrasso FS - Magenta FS";
            case "Z560": return "Abbiategrasso FS - Corsico - Bisceglie M1";

            case "Z401": return "Melzo FS - Vignate - Villa Fiorita M2";
            case "Z402": return "Cernusco M2 - Pioltello FS - S.Felice";
            case "Z403": return "Gorgonzola M2 - Melzo (Circolare)";
            case "Z404": return "Melzo FS - Inzago - Gessate M2";
            case "Z405": return "Gessate M2 - Cassano D'Adda - Treviglio";
            case "Z407": return "Gorgonzola M2 - Truccazzano - Cassano D'Adda";
            case "Z409": return "Rodano - S.Felice - Linate Aeroporto";
            case "Z410": return "Pantigliate - Peschiera - S.Donato M3";
            case "Z411": return "Melzo FS - Settala - S.Donato M3";
            case "Z412": return "Paullo - Peschiera - S.Donato M3";
            case "Z413": return "Paullo - Tribiano - S.Donato M3";
            case "Z415": return "Melegnano - Dresano - S.Donato M3";
            case "Z418": return "S.Zenone FS - Casalmaiocco - Melegnano";
            case "Z419": return "Paullo - Melzo - Gorgonzola M2";
            case "Z420": return "Vizzolo - Melegnano - S.Donato M3";
            case "Z431": return "Melegnano FS - Carpiano/Cerro L. (Circolare)";
            case "Z432": return "Melegnano FS - Vizzolo Ospedale";
            case "Z203": return "Muggiò - Monza FS - Cologno Nord M2";
            case "Z205": return "Limbiate - Varedo - Monza FS";
            case "Z209": return "Cesano FN - Desio - Lissone";
            case "Z219": return "Monza FS - Muggiò - Paderno Dugnano";
            case "Z221": return "Sesto S.G. - Monza FS - Mariano";
            case "Z222": return "Sesto S.G. - Cinisello B. - Monza FS";
            case "Z225": return "Sesto S.G. - Cinisello B. - Nova M.se";
            case "Z227": return "Monza H/Lissone FS - Muggiò - Sesto S.G.";
            case "Z228": return "Seregno FS - Lissone - Monza FS";
            case "Z229": return "Paderno ITC - Cusano - Cinisello B.";
            case "Z231": return "Carate - Giussano - Seregno FS - Desio";
            case "Z232": return "Desio - Seregno - Besana FS";
            case "Z233": return "Triuggio - Albiate - Seregno FS";
            case "Z234": return "Vedano - Lissone - Muggiò";
            case "Z238": return "Lissone FS - Monza Polo Istituzionale";
            case "Z242": return "Desio - Seregno FS - Monticello";
            case "Z250": return "Lissone FS - Cesano FN - Limbiate";
            case "Z251": return "Desio FS - Limbiate - Cesano FN";

            case "Z110": return "Saronno FN - Rho Fiera Milano M1";
            case "Z111": return "Saronno FN - Bovisio Masciago/Desio";
            case "Z112": return "Saronno FN - Legnano (Ospedale Nuovo)";
            case "Z113": return "Saronno FN - Rho FS";
            case "Z114": return "Saronno FN - Palazzolo M.se FN";
            case "Z115": return "Saronno FN - Seregno FS";
            case "Z116": return "Cesano Maderno FN - Seregno FS";
            case "Z117": return "Saronno FN - Cesano Maderno FN";
            case "Z119": return "Saronno FN - Limbiate (Mombello)";
            case "Z120": return "Garbagnate M.Se (Ospedale) - Rho FS";
            case "Z121": return "Bollate Centro FN - Rho FS";
            case "Z122": return "Rho FS - Garbagnate M.Se FN";
            case "Z130": return "Limbiate - Bollate Centro FN";
            case "Z150": return "Cantù - Comasina M3";
            case "Z160": return "Saronno FN - Camnago - Lentate FS";
            case "Z161": return String.format("Saronno FN (%s)", context.getString(R.string.lineaCircolare));
            case "Z163": return "Lazzate - Limbiate (Mombello)";
            case "Z166": return "Seregno FS - Lentate S. Seveso (Copreno)";
            default:
                return context.getString(R.string.directionsNotAvailableFor) + linea;
        }
    }

    public static String getRouteMetadata(@NotNull Context context, String linea) {
        if (linea == null) return context.getString(R.string.directionsNotAvailable);

        switch (linea.toUpperCase().trim()) {
            case "M1": return "Rho Fieramilano - Pero - Molino Dorino - San Leonardo - Bonola - Uruguay - Lampugnano - QT8 - Lotto - Amendola - Buonarroti - Pagano - Conciliazione - Cadorna FN - Cairoli - Cordusio - Duomo - San Babila - Palestro - Porta Venezia - Lima - Loreto - Pasteur - Rovereto - Turro - Gorla - Precotto - Villa San Giovanni - Sesto Marelli - Sesto Rondò - Sesto 1° Maggio FS - Sesto Restellone - Cinisello Monza - Olmi - Baggio - Parri - Bisceglie - Inganni - Primaticcio - Bande Nere - Gambara - De Angeli - Wagner";
            case "M2": return "Assago Milanofiori Forum - Assago Milanofiori Nord - Piazza Abbiategrasso - Famagosta - Romolo - Porta Genova - S. Agostino - S. Ambrogio - Cadorna FN - Lanza - Moscova - Garibaldi FS - Gioia - Centrale FS - Caiazzo - Loreto - Piola - Lambrate FS - Udine - Cimiano - Crescenzago - Cascina Gobba - Cologno Sud - Cologno Centro - Cologno Nord - Vimodrone - Cascina Burrona - Cernusco Sul Naviglio - Villa Fiorita - Cassina De' Pecchi - Bussero - Villa Pompea - Gorgonzola - Cascina Antonietta - Gessate";
            case "M3": return "San Donato - Rogoredo FS - Porto Di Mare - Corvetto - Brenta - Lodi TIBB - Porta Romana - Crocetta - Missori - Duomo - Montenapoleone - Turati - Repubblica - Centrale FS - Sondrio - Zara - Maciachini - Dergano - Affori Centro - Affori FN - Comasina";
            case "M4": return "Linate Aeroporto - Repetti - Stazione Forlanini - Argonne - Susa - Dateo - Tricolore - San Babila - Sforza - Policlinico - Santa Sofia - Vetra - De Amicis - S. Ambrogio - Coni Zugna - California - Bolivar - Tolstoj - Frattini - Gelsomini - Segneri - San Cristoforo";
            case "M5": return "Monza Brianza - Ospedale San Gerardo - Parco Villa Reale - Trento Trieste - Monza FS - Marsala - Campania - Cinisello Monza - Lincoln - Rondinella Crocetta - Testi Gorky - Bignami - Ponale - Bicocca - Ca' Granda - Istria - Marche - Zara - Isola - Garibaldi FS - Monumentale - Cenisio - Gerusalemme - Domodossola FN - Tre Torri - Portello - Lotto - Segesta - San Siro Ippodromo - San Siro (Stadio)";

            case "H": return "Cascina Gobba M2 - Ospedale San Raffaele";

         
            default:
                return context.getString(R.string.directionsNotAvailableFor) + linea;
        }
    }

    public boolean haveMapAvailable(){return tipoDiLinea.contains(getString(R.string.tramLinesScroll)) || this.nomeLinea.contains("z");}

    public String getFrequenza(String lineName){
        switch(lineName) {
            case "M1": return "Sesto FS: 3 min | Rho/Bisceglie: 7-8 min";
            case "M2": return "Gessate: 12-15 min | Assago: 9-10 min";
            case "M3": return "4-5 min";
            case "M4": return "2-3 min";
            case "M5": return "4 min";
            case "H": return "10 min";
            case "S10": return String.format("1 %s - 45 min", getString(R.string.hourPrefix));
            case "S30": return String.format("2 %s", getString(R.string.hoursPrefix));
            case "RE80":
            case "S7":
                return String.format("30 min - 1 %s", getString(R.string.hourPrefix));
            case "S1":
            case "S2":
            case "S3":
            case "S4":
            case "S5":
            case "S6":
            case "S8":
            case "S9":
            case "S11":
            case "S12":
            case "S13":
            case "S19":
            case "S20":
            case "S90":
            case "MXP1":
            case "MXP2":
                return "30 min";
            case "S31":
            case "S40":
            case "S50":
            case "R2":
            case "R5":
            case "R6":
            case "R7":
            case "R13":
            case "R21":
            case "R23":
            case "R25":
            case "R33":
            case "R34":
                return String.format("1 %s", getString(R.string.hourPrefix));
            case "RE1":
            case "RE8":
            case "R1":
            case "R4":
            case "R14":
            case "R16":
            case "R17":
            case "R22":
            case "R27":
            case "R31":
            case "R38":
                return String.format("1 %s - 30 min", getString(R.string.hourPrefix));
            case "R15":
            case "RE2":
            case "RE4":
            case "RE5":
            case "RE6":
            case "RE7":
            case "RE11":
            case "RE13":
                return String.format("1 %s", getString(R.string.hourPrefix));
            case "RE3":
            case "R3":
            case "R8":
            case "R9":
            case "R11":
            case "R12":
            case "R18":
            case "R24":
            case "R32":
            case "R35":
            case "R36":
            case "R37":
            case "R39":
            case "R40":
            case "R41":
                return String.format("2 %s - 1 %s", getString(R.string.hoursPrefix), getString(R.string.hourPrefix));
            case "90":
            case "91":
                return "4-6 min";
            case "92":
                return "7-10 min";
            case "93":
                return "10-12 min";
            default: return getString(R.string.error);
        }
    }

    public String getAccessibility(String line) {
        switch (line){
            case "M1":
            case "M2":
            case "M3":
            case "M4":
            case "M5":
            case "S5":
            case "S6":
            case "S12":
            case "S13":
            case "S20":
            case "S40":
            case "S50":
            case "S90":
            case "RE80":
            case "MXP1":
            case "MXP2":
            case "RE1":
            case "RE2":
            case "RE4":
            case "RE5":
            case "RE6":
            case "RE7":
            case "RE8":
            case "RE11":
            case "RE13":
            case "R4":
            case "R22":
            case "R27":
            case "R38":
            case "90":
            case "91":
            case "92":
                return getString(R.string.fullyAccessible);
            case "S7":
            case "S8":
            case "S9":
            case "1":
            case "5":
            case "10":
            case "19":
            case "33":
            case "R9":
            case "R11":
            case "R12":
            case "R15":
            case "R18":
            case "R24":
            case "R25":
            case "R32":
            case "R35":
            case "R36":
            case "R37":
            case "R39":
            case "R40":
            case "R41":
                return getString(R.string.nonAccessible);
            default:
                return getString(R.string.partiallyTitle);
        }
    }

    private void loadGTFSData() {
        if (nomeLinea == null) return;
        String url = "https://cdn.lavorami.it/gtfs/" + nomeLinea.toLowerCase() + ".json";

        if (arriviProgressBar != null) arriviProgressBar.setVisibility(View.VISIBLE);

        GTFSHelper.load(url, new GTFSHelper.GTFSCallback() {
            @Override
            public void onSuccess(GTFSHelper.GTFSRoute route) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    routeData = route;
                    if (arriviProgressBar != null) arriviProgressBar.setVisibility(View.GONE);
                    setupStopDropdown();
                    refreshRealtime(LinesDetailActivity.this::updateArriviList);
                });
            }

            @Override
            public void onError() {
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (arriviProgressBar != null) arriviProgressBar.setVisibility(View.GONE);
                    Toast.makeText(LinesDetailActivity.this, getString(R.string.unknownErrorToast), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void setupStopDropdown() {
        if (routeData == null || dropdownFermate == null) return;

        List<String> stopNames = new ArrayList<>();
        final List<String> stopIds = new ArrayList<>();

        List<Map.Entry<String, GTFSHelper.GTFSStop>> sortedStops = new ArrayList<>(routeData.stops.entrySet());
        Collections.sort(sortedStops, (e1, e2) -> e1.getValue().name.compareTo(e2.getValue().name));

        for (Map.Entry<String, GTFSHelper.GTFSStop> entry : sortedStops) {
            stopNames.add(entry.getValue().name);
            stopIds.add(entry.getKey());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, stopNames);
        dropdownFermate.setAdapter(adapter);

        dropdownFermate.setOnItemClickListener((parent, view, position, id) -> {
            ActivityUtils.triggerFeedback(this);
            selectedStopId = stopIds.get(position);
            updateArriviList();
        });

        if (!stopIds.isEmpty() && selectedStopId == null) {
            selectedStopId = stopIds.get(0);
            dropdownFermate.setText(stopNames.get(0), false);
            updateArriviList();
        }
    }

    private void updateArriviList() {
        if (routeData == null || selectedStopId == null) return;

        Map<String, List<GTFSHelper.Departure>> departuresByDir = GTFSHelper.getDepartures(this, selectedStopId, routeData, 3, freshRealtime());

        if (departuresByDir == null || departuresByDir.isEmpty()) {
            arriviRecyclerView.setVisibility(View.GONE);
            arriviEmptyState.setVisibility(View.VISIBLE);
        }
        else {
            arriviEmptyState.setVisibility(View.GONE);
            if (arriviRecyclerView != null) {
                arriviRecyclerView.setVisibility(View.VISIBLE);
                arriviRecyclerView.setAdapter(new ArriviAdapter(departuresByDir));
            }
        }

        scheduleArriviRefresh();
    }

    private void scheduleArriviRefresh() {
        handler.removeCallbacks(arriviRunnable);
        arriviRunnable = () -> refreshRealtime(LinesDetailActivity.this::updateArriviList);
        handler.postDelayed(arriviRunnable, 10000);
    }

    private boolean isChipTransitioning = false;
    private boolean pendingChipUpdate = false;
    private void updateChipGroupSizes(ChipGroup chipGroup) {
        if (chipGroup.getWidth() == 0) {
            chipGroup.getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        chipGroup.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        updateChipGroupSizes(chipGroup);
                    }
                }
            );
            return;
        }

        if (isChipTransitioning) {
            pendingChipUpdate = true;
            return;
        }

        int childCount = chipGroup.getChildCount();
        if (childCount == 0) return;

        float density = chipGroup.getContext().getResources().getDisplayMetrics().density;
        int unselectedWidth = (int) (70 * density);
        float chipSpacing = chipGroup.getChipSpacingHorizontal();
        int totalWidth = chipGroup.getWidth() - chipGroup.getPaddingLeft() - chipGroup.getPaddingRight();

        ArrayList<Chip> visibleChips = new ArrayList<>(childCount);
        Chip selectedChip = null;

        for (int i = 0; i < childCount; i++) {
            View child = chipGroup.getChildAt(i);
            if (child instanceof Chip && child.getVisibility() != View.GONE) {
                Chip chip = (Chip) child;
                visibleChips.add(chip);
                if (chip.isChecked()) selectedChip = chip;
            }
        }

        int totalVisibleCount = visibleChips.size();
        if (totalVisibleCount == 0) return;

        int visibleUnselectedCount = totalVisibleCount - (selectedChip != null ? 1 : 0);
        int totalSpacingSpace = (int) ((totalVisibleCount - 1) * chipSpacing);
        int totalUnselectedSpace = visibleUnselectedCount * unselectedWidth;
        int remainingWidth = totalWidth - totalUnselectedSpace - totalSpacingSpace;

        boolean animate = chipGroup.getTag() != null;
        if (animate) {
            isChipTransitioning = true;

            ChangeBounds changeBounds = new ChangeBounds();
            changeBounds.setDuration(250);
            changeBounds.addListener(new TransitionListenerAdapter() {
                @Override
                public void onTransitionEnd(Transition transition) {
                    isChipTransitioning = false;

                    if (pendingChipUpdate) {
                        pendingChipUpdate = false;
                        updateChipGroupSizes(chipGroup);
                    }
                }
            });

            TransitionManager.beginDelayedTransition(chipGroup, changeBounds);
        }
        chipGroup.setTag(Boolean.TRUE);

        for (int i = 0; i < totalVisibleCount; i++) {
            Chip chip = visibleChips.get(i);
            ViewGroup.LayoutParams params = chip.getLayoutParams();

            if (chip == selectedChip) {
                if (params.width != remainingWidth) {
                    params.width = remainingWidth;
                    chip.setLayoutParams(params);
                }

                int textResId = getChipTextResId(chip.getId());
                String targetText = chip.getContext().getString(textResId);
                if (!targetText.equals(chip.getText().toString())) chip.setText(targetText);

                float textWidth = chip.getPaint().measureText(targetText);
                float iconSize = chip.getChipIconSize();
                float itemSpacing = 6 * density;
                float totalContentWidth = iconSize + itemSpacing + textWidth;
                int calculatedStartPadding = 0;
                if (remainingWidth > totalContentWidth) calculatedStartPadding = (int) ((remainingWidth - totalContentWidth) / 2);

                chip.setChipBackgroundColor(ColorStateList.valueOf(coloreLinea));
                safelyUpdatePadding(chip, calculatedStartPadding, (int) itemSpacing, 0, 0);
            }
            else {
                if (params.width != unselectedWidth) {
                    params.width = unselectedWidth;
                    chip.setLayoutParams(params);
                }

                if (chip.getText().length() > 0) chip.setText("");

                chip.setChipBackgroundColor(ColorStateList.valueOf(ColorUtils.setAlphaComponent(coloreLinea, 38)));
                float iconSize = chip.getChipIconSize();
                int calculatedIconPadding = (int) ((unselectedWidth - iconSize) / 2);
                safelyUpdatePadding(chip, calculatedIconPadding, 0, 0, 0);
            }
        }
    }

    private void safelyUpdatePadding(Chip chip, int iconStart, int iconEnd, int textStart, int textEnd) {
        if (chip.getIconStartPadding() != iconStart) chip.setIconStartPadding(iconStart);
        if (chip.getIconEndPadding() != iconEnd) chip.setIconEndPadding(iconEnd);
        if (chip.getTextStartPadding() != textStart) chip.setTextStartPadding(textStart);
        if (chip.getTextEndPadding() != textEnd) chip.setTextEndPadding(textEnd);
        if (chip.getChipStartPadding() != 0f) chip.setChipStartPadding(0f);
        if (chip.getChipEndPadding() != 0f) chip.setChipEndPadding(0f);
    }

    private int getChipTextResId(int chipId) {
        if (chipId == R.id.chipMappa) return R.string.mapChip;
        if (chipId == R.id.chipLavoriInCorso) return R.string.lineWorksChip;
        if (chipId == R.id.chipInterscambi) return R.string.interchangesChip;
        if (chipId == R.id.chipArrivi) return R.string.arrivalsChipText;

        return 0;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        handler.removeCallbacksAndMessages(null);
        executor.shutdownNow();
        interchangeHandler.removeCallbacksAndMessages(null);
        interchangeHandler.removeCallbacksAndMessages(null);

        dismissActiveBranchDialog();
        dismissActiveAllArrivalsDialog();
    }

    private class ArriviAdapter extends RecyclerView.Adapter<ArriviAdapter.ArrivalsView> {
        private final List<String> directions;
        private final Map<String, List<GTFSHelper.Departure>> data;

        ArriviAdapter(Map<String, List<GTFSHelper.Departure>> data) {
            this.data = data;
            this.directions = new ArrayList<>(data.keySet());
            Collections.sort(directions);
        }

        @NonNull
        @Override
        public ArrivalsView onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_arrivi_direction, parent, false);
            return new ArrivalsView(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ArrivalsView holder, int position) {
            String dirId = directions.get(position);
            List<GTFSHelper.Departure> deps = data.get(dirId);

            if (deps != null && !deps.isEmpty()) {
                GTFSHelper.Departure first = deps.get(0);
                holder.txtDirectionHeadsign.setText(buildHeadsignText(first.headsign));

                int colorFirst;
                if (first.minutesFromNow < 10) {
                    if (first.minutesFromNow < 5)
                        colorFirst = (first.minutesFromNow == 0) ? Color.parseColor("#FFEB3B") : Color.parseColor("#F44336");
                    else
                        colorFirst = Color.parseColor("#FF9800");
                }
                else colorFirst = Color.parseColor("#4CAF50");

                if(first.minutesFromNow > 5)
                    holder.iconFirstClock.setImageDrawable(getDrawable(R.drawable.ic_clock_three));
                else {
                    if(first.minutesFromNow < 1) holder.iconFirstClock.setImageDrawable(getDrawable(R.drawable.ic_clock_one));
                    if(first.minutesFromNow < 2) holder.iconFirstClock.setImageDrawable(getDrawable(R.drawable.ic_clock_two));
                    else holder.iconFirstClock.setImageDrawable(getDrawable(R.drawable.ic_clock_three));
                }

                holder.iconFirstClock.setColorFilter(colorFirst);
                holder.txtFirstMins.setTextColor(colorFirst);

                if (first.minutesFromNow == 0) holder.txtFirstMins.setText(getString(R.string.leavingTitle));
                else if (first.minutesFromNow >= 60) {
                    int hours = first.minutesFromNow / 60;
                    int mins = first.minutesFromNow % 60;

                    if (mins == 0) holder.txtFirstMins.setText(hours + " h");
                    else holder.txtFirstMins.setText(hours + " h " + mins + " min");
                }
                else holder.txtFirstMins.setText(first.minutesFromNow + " min");

                holder.txtFirstTime.setText(first.time);
                bindBusDisclaimer(holder.txtBusDisclaimer, first);

                holder.containerOtherDepartures.removeAllViews();
                if (deps.size() > 1) {
                    holder.dividerArrivi.setVisibility(View.VISIBLE);
                    holder.containerOtherDepartures.setVisibility(View.VISIBLE);

                    for (int i = 1; i < Math.min(deps.size(), 3); i++) {
                        GTFSHelper.Departure dep = deps.get(i);
                        View otherDepView = LayoutInflater.from(holder.itemView.getContext()).inflate(R.layout.item_arrivi_secondary, holder.containerOtherDepartures, false);

                        TextView txtMins = otherDepView.findViewById(R.id.txtSecMins);
                        TextView txtTime = otherDepView.findViewById(R.id.txtSecTime);
                        if (dep.minutesFromNow >= 60) {
                            int hours = dep.minutesFromNow / 60;
                            int mins = dep.minutesFromNow % 60;

                            if (mins == 0) txtMins.setText(hours + " h");
                            else txtMins.setText(hours + " h " + mins + " min");
                        }
                        else txtMins.setText(dep.minutesFromNow + " min");
                        txtTime.setText(timeWithDelay(dep));

                        holder.containerOtherDepartures.addView(otherDepView);
                    }
                }
                else {
                    holder.nextArrivals.setVisibility(View.GONE);
                    holder.dividerArrivi.setVisibility(View.GONE);
                    holder.containerOtherDepartures.setVisibility(View.GONE);
                }

                if (holder.btnViewAllArrivals != null) {
                    holder.btnViewAllArrivals.setOnClickListener(v -> {
                        String headsignStr = (first.headsign != null) ? first.headsign : "";
                        showAllArrivalsBottomSheet(dirId, headsignStr);
                    });
                }

                //*STRIKE BANNER
                /// Update Strike banner visibility
                int firstEmptySpace = tipoDiLinea.indexOf(" ");
                boolean isCompanyInStrike = strikeCDNResponse.getStrikeCompanies().contains(tipoDiLinea.substring(0, firstEmptySpace));

                holder.strikeNowBanner.setVisibility((isCompanyInStrike && strikeCDNResponse.isStrikeEnabled() && strikeCDNResponse.isStrikeToday()) ? View.VISIBLE : View.GONE);

                //*MODIFIED TIMETABLES
                /// Update the modified TimeTable banner visibility and text
                calcolaModificheOrarie();

                holder.orariModificatiBanner.setVisibility((workContainingTimetablesModifications) ? View.VISIBLE : View.GONE);
                holder.txtModifiedTimetableDeps.setText(String.format(getString(R.string.orariModificatiDeps), tipoDiLinea.split(" ")[0]));
            }
        }

        private String buildHeadsignText(String headsign) {
            if (headsign == null) return "";

            String selectedStopName = null;
            if (routeData != null && routeData.stops != null && selectedStopId != null) {
                GTFSHelper.GTFSStop stop = routeData.stops.get(selectedStopId);
                if (stop != null) selectedStopName = stop.name;
            }

            boolean isSameAsStop = selectedStopName != null && headsign.trim().equalsIgnoreCase(selectedStopName.trim());
            String prefix = isSameAsStop ? getString(R.string.nextArrivalsTitle) : getString(R.string.directionTitleArrivals);

            return prefix + headsign.toUpperCase();
        }

        @Override
        public int getItemCount() {return directions.size();}

        class ArrivalsView extends RecyclerView.ViewHolder {
            TextView txtDirectionHeadsign, txtFirstMins, txtFirstTime, nextArrivals, txtBusDisclaimer, txtModifiedTimetableDeps;
            ImageView iconFirstClock;
            View dividerArrivi;
            FlexboxLayout containerOtherDepartures;
            LinearLayout strikeNowBanner, orariModificatiBanner;
            MaterialButton btnViewAllArrivals;

            ArrivalsView(View view) {
                super(view);

                txtDirectionHeadsign = view.findViewById(R.id.txtDirectionHeadsign);
                iconFirstClock = view.findViewById(R.id.iconFirstClock);
                txtFirstMins = view.findViewById(R.id.txtFirstMins);
                txtFirstTime = view.findViewById(R.id.txtFirstTime);
                txtBusDisclaimer = view.findViewById(R.id.txtBusDisclaimer);
                txtModifiedTimetableDeps = view.findViewById(R.id.orariModificatiDeps);
                dividerArrivi = view.findViewById(R.id.dividerArrivi);
                containerOtherDepartures = view.findViewById(R.id.containerOtherDepartures);
                nextArrivals = view.findViewById(R.id.nextArrivals);
                strikeNowBanner = view.findViewById(R.id.strikeNowBanner);
                orariModificatiBanner = view.findViewById(R.id.orariModificatiBanner);
                btnViewAllArrivals = view.findViewById(R.id.btnViewAllArrivals);
            }
        }
    }

    private BottomSheetDialog activeAllArrivalsDialog;
    private final Handler allArrivalsHandler = new Handler(Looper.getMainLooper());

    private void dismissActiveAllArrivalsDialog() {
        allArrivalsHandler.removeCallbacksAndMessages(null);
        if (activeAllArrivalsDialog != null && activeAllArrivalsDialog.isShowing()) {
            try {
                activeAllArrivalsDialog.dismiss();
            }
            catch (Exception ignored) {}
        }
        activeAllArrivalsDialog = null;
    }

    private void showAllArrivalsBottomSheet(String dirId, String headsign) {
        if (routeData == null || selectedStopId == null) return;

        dismissActiveAllArrivalsDialog();

        Map<String, List<GTFSHelper.Departure>> allDeparturesByDir = GTFSHelper.getDepartures(this, selectedStopId, routeData, Integer.MAX_VALUE, freshRealtime());
        List<GTFSHelper.Departure> departures = (allDeparturesByDir != null) ? allDeparturesByDir.get(dirId) : null;

        if (departures == null || departures.isEmpty()) return;

        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        activeAllArrivalsDialog = bottomSheetDialog;

        View sheetView = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_all_arrivals, null);

        View closeBtn = sheetView.findViewById(R.id.close_btn);
        TextView sheetTitle = sheetView.findViewById(R.id.sheetTitle);
        TextView sheetSubtitle = sheetView.findViewById(R.id.sheetSubtitle);
        RecyclerView rvAllArrivi = sheetView.findViewById(R.id.rvAllArrivi);

        GTFSHelper.GTFSStop stop = routeData.stops.get(selectedStopId);
        final String stopName = (stop != null && stop.name != null) ? stop.name : "";

        if (sheetTitle != null) sheetTitle.setText(getString(R.string.allArrivalsTitle));
        if (sheetSubtitle != null && headsign != null) sheetSubtitle.setText(stopName.toUpperCase());

        if (closeBtn != null) closeBtn.setOnClickListener(v -> bottomSheetDialog.dismiss());

        AllArrivalsAdapter adapter = new AllArrivalsAdapter(departures);
        if (rvAllArrivi != null) {
            rvAllArrivi.setLayoutManager(new LinearLayoutManager(this));
            rvAllArrivi.setAdapter(adapter);
        }

        bottomSheetDialog.setContentView(sheetView);

        bottomSheetDialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog d = (BottomSheetDialog) dialogInterface;
            FrameLayout bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);

            if (bottomSheet != null) {
                bottomSheet.setBackgroundColor(Color.TRANSPARENT);
                BottomSheetBehavior<FrameLayout> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
        });

        bottomSheetDialog.setOnDismissListener(d -> {
            allArrivalsHandler.removeCallbacksAndMessages(null);
            if (activeAllArrivalsDialog == bottomSheetDialog)
                activeAllArrivalsDialog = null;
        });

        Runnable refreshRunnable = new Runnable() {
            @Override
            public void run() {
                if (routeData != null && selectedStopId != null) {
                    Map<String, List<GTFSHelper.Departure>> updatedMap = GTFSHelper.getDepartures(LinesDetailActivity.this, selectedStopId, routeData, Integer.MAX_VALUE, freshRealtime());
                    List<GTFSHelper.Departure> updatedList = (updatedMap != null) ? updatedMap.get(dirId) : null;

                    adapter.updateData(updatedList);
                }
                allArrivalsHandler.postDelayed(this, 10000);
            }
        };
        allArrivalsHandler.postDelayed(refreshRunnable, 10000);

        bottomSheetDialog.show();
    }

    private class AllArrivalsAdapter extends RecyclerView.Adapter<AllArrivalsAdapter.ViewHolder> {
        private final List<GTFSHelper.Departure> departures = new ArrayList<>();

        AllArrivalsAdapter(List<GTFSHelper.Departure> departures) {
            if (departures != null) this.departures.addAll(departures);
        }

        public void updateData(List<GTFSHelper.Departure> newDepartures) {
            this.departures.clear();
            if (newDepartures != null) this.departures.addAll(newDepartures);

            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_orario_arrivo, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            GTFSHelper.Departure dep = departures.get(position);

            holder.txtTime.setText(timeWithDelay(dep));

            if (dep.minutesFromNow == 0)
                holder.txtMins.setText(getString(R.string.leavingTitle));
            else if (dep.minutesFromNow >= 60) {
                int hours = dep.minutesFromNow / 60;
                int mins = dep.minutesFromNow % 60;

                if (mins == 0) holder.txtMins.setText("• " + hours + " h");
                else holder.txtMins.setText("• " + hours + " h " + mins + " min");
            }
            else holder.txtMins.setText("• " + dep.minutesFromNow + " min");

            if (dep.headsign != null) {
                holder.txtHeadsign.setText("→ " + dep.headsign.toUpperCase());
                holder.txtHeadsign.setVisibility(View.VISIBLE);
            }
            else holder.txtHeadsign.setVisibility(View.GONE);

            if (position == 0) holder.lineTop.setVisibility(View.INVISIBLE);
            else holder.lineTop.setVisibility(View.VISIBLE);

            if (position == departures.size() - 1) holder.lineBottom.setVisibility(View.INVISIBLE);
            else holder.lineBottom.setVisibility(View.VISIBLE);

            if (coloreLinea != 0) {
                holder.lineTop.setBackgroundColor(coloreLinea);
                holder.lineBottom.setBackgroundColor(coloreLinea);
                if (holder.dotOrario != null) {
                    Drawable dotDrawable = holder.dotOrario.getBackground();
                    
                    if (dotDrawable != null) {
                        dotDrawable = dotDrawable.mutate();
                        if (dotDrawable instanceof GradientDrawable) ((GradientDrawable) dotDrawable).setStroke((int) (3 * getResources().getDisplayMetrics().density), coloreLinea);
                        else DrawableCompat.setTint(dotDrawable, coloreLinea);

                        holder.dotOrario.setBackground(dotDrawable);
                    }
                }
            }
        }

        @Override
        public int getItemCount() {
            return departures.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            View lineTop, lineBottom, dotOrario;
            TextView txtTime, txtMins, txtHeadsign;

            ViewHolder(View view) {
                super(view);
                lineTop = view.findViewById(R.id.lineTop);
                lineBottom = view.findViewById(R.id.lineBottom);
                dotOrario = view.findViewById(R.id.dotOrario);
                txtTime = view.findViewById(R.id.txtTime);
                txtMins = view.findViewById(R.id.txtMins);
                txtHeadsign = view.findViewById(R.id.txtHeadsign);
            }
        }
    }

    private void syncYourLinesToSupabase(Set<String> yourLinesSet) {
        /// This method syncs the user data to main cloud of LavoraMi.
        /// @PARAMETERS
        /// Set<String> yourLinesSet is the data to save, fetched from localData.

        if (sessionManager != null && sessionManager.isLoggedIn()) {
            Set<String> favoritesSet = DataManager.getStringArray(DataKeys.KEY_FAVORITE_LINES, new HashSet<>());

            ArrayList<String> favoritesList = new ArrayList<>(favoritesSet);
            ArrayList<String> yourLinesList = new ArrayList<>(yourLinesSet);

            String userEmail = sessionManager.getUserEmail();
            String token = sessionManager.getToken();

            SupabaseDataManager supabaseDataManager = new SupabaseDataManager(this, api, SupabaseANON, token, userEmail);

            supabaseDataManager.saveFavoritesAndLines(favoritesList, yourLinesList, new SupabaseDataManager.DataCallback<Void>() {
                @Override
                public void onSuccess(Void result) {Log.d("SUPABASE_SYNC", "Tue Linee aggiornate nel cloud!");}

                @Override
                public void onError(String error) {
                    Toast.makeText(LinesDetailActivity.this, getString(R.string.connectionErrorCloudToast), Toast.LENGTH_SHORT).show();
                    Log.e("SUPABASE_SYNC", "Errore salvataggio linee nel cloud: " + error);
                }
            });
        }
        else if(!DataManager.getBoolData(DataKeys.KEY_SUGGESTION_ACCOUNT_SHOWN, false)){
            DialogHelper.createDefaultDialog(this, getString(R.string.saveYourLinesTitle), getString(R.string.saveYourLinesDeps));
            DataManager.saveBoolData(DataKeys.KEY_SUGGESTION_ACCOUNT_SHOWN, true);
        }
    }

    private void checkForMetroStatus(String lineName, TextView statusText, ImageView lineaRegolareIcon, LinearLayout lineaRegolareLayout){
        /// In this section of the code, we GET the gtfs file from our CDN and load the Strikes Configuration.
        APIWorks apiworks = RetrofitManager.get().create(APIWorks.class);

        apiworks.getMetroStatus().enqueue(new Callback<MetroStatusDescriptor>() {
            @Override
            public void onResponse(Call<MetroStatusDescriptor> call, Response<MetroStatusDescriptor> response) {
                if(response.isSuccessful()){
                    int index;
                    switch (lineName) {
                        case "M1": index = 0; break;
                        case "M2": index = 1; break;
                        case "M3": index = 2; break;
                        case "M4": index = 3; break;
                        case "M5": index = 4; break;
                        default: return;
                    }

                    MetroStatusDescriptor body = response.body();
                    String closingTime = body.getOrariChiusura()[index];
                    String openingTime = isGiornoFestivo() ? body.getOrariAperturaFestivi()[index] : body.getOrariApertura()[index];

                    if (isMetroChiusaOra(closingTime, openingTime))
                        setupMetroStatus("Chiusa", statusText, lineaRegolareIcon, lineaRegolareLayout, body.getMessageCurrentStatus());
                    else
                        setupMetroStatus(body.getMetroStatus()[index], statusText, lineaRegolareIcon, lineaRegolareLayout, body.getMessageCurrentStatus());
                }
            }

            @Override
            public void onFailure(Call<MetroStatusDescriptor> call, Throwable t) {
                Toast.makeText(LinesDetailActivity.this, getString(R.string.unknownErrorToast), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean isGiornoFestivo() {
        int dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        return dayOfWeek == Calendar.SUNDAY;
    }

    private boolean isMetroChiusaOra(String closingTime, String openingTime) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.ITALY);

            Date parsedClosing = sdf.parse(closingTime);
            Date parsedOpening = sdf.parse(openingTime);
            if (parsedClosing == null || parsedOpening == null) return false;

            Calendar now = Calendar.getInstance();

            Calendar closing = (Calendar) now.clone();
            Calendar closingTmp = Calendar.getInstance();
            closingTmp.setTime(parsedClosing);
            closing.set(Calendar.HOUR_OF_DAY, closingTmp.get(Calendar.HOUR_OF_DAY));
            closing.set(Calendar.MINUTE, closingTmp.get(Calendar.MINUTE));
            closing.set(Calendar.SECOND, 0);
            closing.set(Calendar.MILLISECOND, 0);

            Calendar opening = (Calendar) now.clone();
            Calendar openingTmp = Calendar.getInstance();
            openingTmp.setTime(parsedOpening);
            opening.set(Calendar.HOUR_OF_DAY, openingTmp.get(Calendar.HOUR_OF_DAY));
            opening.set(Calendar.MINUTE, openingTmp.get(Calendar.MINUTE));
            opening.set(Calendar.SECOND, 0);
            opening.set(Calendar.MILLISECOND, 0);

            boolean isAfterOrEqualClosing = !now.before(closing);
            boolean isBeforeOpening = now.before(opening);

            if (closing.before(opening)) return isAfterOrEqualClosing && isBeforeOpening;
            else return isAfterOrEqualClosing || isBeforeOpening;
        }
        catch (ParseException e) {return false;}
    }

    private void setupMetroStatus(String lineStatus, TextView statusText, ImageView lineaRegolareIcon, LinearLayout lineaRegolareLayout, String metroMessageStatus) {
        int baseColor = ContextCompat.getColor(this, R.color.M2);
        ImageView infoIconStatus = findViewById(R.id.infoLineStatusIcon);
        float density = getResources().getDisplayMetrics().density;

        switch (lineStatus) {
            case "Regolare":
                baseColor = ContextCompat.getColor(this, R.color.M2);
                lineaRegolareIcon.setImageResource(R.drawable.ic_checkmark_metro);
                lineaRegolareIcon.getLayoutParams().width = 40;
                lineaRegolareIcon.getLayoutParams().height = 40;
                statusText.setText(getString(R.string.metroStatoRegolare));
                statusText.setPaddingRelative(0, Math.round(density*6), Math.round(density*10), Math.round(density*6));
                infoIconStatus.setVisibility(View.GONE);
                break;
            case "Rallentata":
                baseColor = ContextCompat.getColor(this, R.color.amber_on_banner);
                lineaRegolareIcon.setImageResource(R.drawable.ic_clock_exclamation);
                lineaRegolareIcon.getLayoutParams().width = 40;
                lineaRegolareIcon.getLayoutParams().height = 40;
                statusText.setText(getString(R.string.metroStatoRallentata));
                infoIconStatus.setVisibility(View.VISIBLE);
                break;
            case "Tratta Sospesa":
                baseColor = ContextCompat.getColor(this, R.color.redMetro);
                lineaRegolareIcon.setImageResource(R.drawable.ic_triangle_warning);
                lineaRegolareIcon.getLayoutParams().width = 40;
                lineaRegolareIcon.getLayoutParams().height = 40;
                statusText.setText(getString(R.string.metroStatoTrattaSospesa));
                infoIconStatus.setVisibility(View.VISIBLE);
                break;
            case "Fermata Sospesa":
                baseColor = ContextCompat.getColor(this, R.color.amber_on_banner);
                lineaRegolareIcon.setImageResource(R.drawable.ic_triangle_warning);
                lineaRegolareIcon.getLayoutParams().width = 40;
                lineaRegolareIcon.getLayoutParams().height = 40;
                statusText.setText(getString(R.string.metroStatoFermataSospesa));
                infoIconStatus.setVisibility(View.VISIBLE);
                break;
            case "Fermate Sospese":
                baseColor = ContextCompat.getColor(this, R.color.amber_on_banner);
                lineaRegolareIcon.setImageResource(R.drawable.ic_triangle_warning);
                lineaRegolareIcon.getLayoutParams().width = 40;
                lineaRegolareIcon.getLayoutParams().height = 40;
                statusText.setText(getString(R.string.metroStatoFermateSospese));
                infoIconStatus.setVisibility(View.VISIBLE);
                break;
            case "Interrotta":
                baseColor = ContextCompat.getColor(this, R.color.redMetro);
                lineaRegolareIcon.setImageResource(R.drawable.ic_close_browser);
                lineaRegolareIcon.getLayoutParams().width = 40;
                lineaRegolareIcon.getLayoutParams().height = 40;
                statusText.setText(getString(R.string.metroStatoInterrotta));
                infoIconStatus.setVisibility(View.VISIBLE);
                break;
            case "Info":
                baseColor = ContextCompat.getColor(this, R.color.RE80);
                lineaRegolareIcon.setImageResource(R.drawable.ic_info_metro);
                lineaRegolareIcon.getLayoutParams().width = 30;
                lineaRegolareIcon.getLayoutParams().height = 30;
                statusText.setText(getString(R.string.infoMetro));
                infoIconStatus.setVisibility(View.VISIBLE);
                break;
            case "Chiusa":
                baseColor = ContextCompat.getColor(this, R.color.S12);
                lineaRegolareIcon.setImageResource(R.drawable.ic_dark);
                lineaRegolareIcon.getLayoutParams().width = 40;
                lineaRegolareIcon.getLayoutParams().height = 40;
                statusText.setText(getString(R.string.metroStatoChiusa));
                statusText.setPaddingRelative(0, Math.round(density*6), Math.round(density*10), Math.round(density*6));
                infoIconStatus.setVisibility(View.GONE);
                break;
        }

        int alpha = Color.alpha(baseColor);
        int newAlpha = (int) (alpha * 0.65f);
        int colorWithAlpha = Color.argb(newAlpha, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor));

        lineaRegolareLayout.setBackgroundTintList(ColorStateList.valueOf(colorWithAlpha));
        infoIconStatus.setOnClickListener(v -> {
            ActivityUtils.triggerFeedback(this);
            DialogHelper.createDefaultDialog(this, getString(R.string.metroStatoTitle), metroMessageStatus);
        });
        if(!(lineStatus.equals("Regolare") || lineStatus.equals("Chiusa")))
            statusText.setOnClickListener(v -> {
                ActivityUtils.triggerFeedback(this);
                DialogHelper.createDefaultDialog(this, getString(R.string.metroStatoTitle), metroMessageStatus);
            });
    }

    public void showDialogTutorialBus() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_map_tutorial_bus);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        Button btnClose = dialog.findViewById(R.id.btn_close_tutorial);
        btnClose.setEnabled(true);

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    public void showDialogTutorialTram() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_map_tutorial_tram);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        Button btnClose = dialog.findViewById(R.id.btn_close_tutorial);
        btnClose.setEnabled(true);

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private String espandiAbbreviazioni(String testo) {
        if (testo == null) return null;

        String risultato = testo;
        for (Map.Entry<String, String> entry : dizionarioAbbreviazioni.entrySet()) {
            String abbreviazione = entry.getKey();
            String espansa = entry.getValue();

            String abbreviazioneEscaped = Pattern.quote(abbreviazione);

            String regex = "(?i)(?<=^|\\s)" + abbreviazioneEscaped + "(?=\\s|$)";
            risultato = risultato.replaceAll(regex, Matcher.quoteReplacement(espansa));
        }

        return risultato;
    }

    private void selezionaInterscambioDaMappa(String nomeStazioneMappa) {
        if (branchViewCache.isEmpty() || nomeStazioneMappa == null) {
            Toast.makeText(this, getString(R.string.loadingIntechanges), Toast.LENGTH_SHORT).show();
            return;
        }

        nomeStazioneMappa = espandiAbbreviazioni(nomeStazioneMappa);

        String chiaveAttuale = (selectedBranch != null) ? selectedBranch : "Main";
        List<View> viewsAttuali = branchViewCache.get(chiaveAttuale);

        String branchTrovato = null;
        View viewTrovata = null;

        if (viewsAttuali != null) {
            for (View card : viewsAttuali) {
                TextView titolo = card.findViewById(R.id.txtTitle);
                if (titolo == null) continue;

                String testoTitolo = titolo.getText().toString();
                if (testoTitolo.toLowerCase().contains(nomeStazioneMappa.toLowerCase()) || (nomeStazioneMappa.equalsIgnoreCase("Lodi TIBB") && testoTitolo.equalsIgnoreCase("Milano Scalo Romana"))) {
                    branchTrovato = chiaveAttuale;
                    viewTrovata = card;
                    break;
                }
            }
        }

        if (viewTrovata == null) {
            for (Map.Entry<String, List<View>> entry : branchViewCache.entrySet()) {
                for (View card : entry.getValue()) {
                    TextView titolo = card.findViewById(R.id.txtTitle);
                    if (titolo == null) continue;

                    String testoTitolo = titolo.getText().toString();
                    if (testoTitolo.toLowerCase().contains(nomeStazioneMappa.toLowerCase()) || (nomeStazioneMappa.equalsIgnoreCase("Lodi TIBB") && testoTitolo.equalsIgnoreCase("Milano Scalo Romana"))) {
                        branchTrovato = entry.getKey();
                        viewTrovata = card;
                        break;
                    }
                    else {
                        String[] nomeStazioneSplit = nomeStazioneMappa.split("\\s");
                        for(String parola : nomeStazioneSplit){
                            if (testoTitolo.toLowerCase().contains(parola.toLowerCase())) {
                                branchTrovato = entry.getKey();
                                viewTrovata = card;
                                break;
                            }
                        }
                        if(viewTrovata != null) break;
                    }
                }
                if (viewTrovata != null) break;
            }
        }

        if (viewTrovata == null) {
            Toast.makeText(this, R.string.noInterchanges, Toast.LENGTH_SHORT).show();
            return;
        }

        ActivityUtils.triggerFeedback(this);
        dismissActiveBranchDialog();

        findViewById(R.id.mapCard).setVisibility(View.GONE);
        findViewById(R.id.containerLavori).setVisibility(View.GONE);
        findViewById(R.id.containerInterscambi).setVisibility(View.VISIBLE);

        lavoriWrapper.setVisibility(View.GONE);
        lavoriNested.setVisibility(View.GONE);
        arriviWrapper.setVisibility(View.GONE);
        arriviNested.setVisibility(View.GONE);
        findViewById(R.id.emptyViewContainer).setVisibility(View.GONE);

        Chip chipMappa = findViewById(R.id.chipMappa);
        Chip chipInterscambi = findViewById(R.id.chipInterscambi);
        chipInterscambi.setChecked(true);
        chipMappa.setChecked(false);

        boolean branchCambiato = (branchTrovato != null && !branchTrovato.equals(selectedBranch));
        if (branchCambiato) {
            selectedBranch = branchTrovato;

            Button btnBranch = findViewById(R.id.buttonSelectBranch);
            if (btnBranch != null) {
                if(!"Main".equals(selectedBranch))
                    btnBranch.setText(selectedBranch);
            }

            LinearLayout container = findViewById(R.id.containerInterscambi);
            applyBranchFromCache(container, new ArrayList<>());
        }

        mostraInterscambiCaricati(null);
        updateChipGroupSizes(detActionGroup);

        View finalViewTrovata = viewTrovata;
        View scrollContainer = trovaScrollParent(finalViewTrovata);

        handler.post(() -> {
            if (scrollContainer instanceof NestedScrollView) {
                NestedScrollView nsv = (NestedScrollView) scrollContainer;
                int[] location = new int[2];
                int[] scrollLocation = new int[2];

                finalViewTrovata.getLocationOnScreen(location);
                nsv.getLocationOnScreen(scrollLocation);

                int targetY = nsv.getScrollY() + (location[1] - scrollLocation[1]) - (int) (24 * getResources().getDisplayMetrics().density);
                nsv.smoothScrollTo(0, Math.max(targetY, 0));
            }
            else if (scrollContainer instanceof ScrollView) {
                ScrollView scrollViewInterchanges = (ScrollView) scrollContainer;
                int[] location = new int[2];
                int[] scrollLocation = new int[2];

                finalViewTrovata.getLocationOnScreen(location);
                scrollViewInterchanges.getLocationOnScreen(scrollLocation);

                int targetY = scrollViewInterchanges.getScrollY() + (location[1] - scrollLocation[1]) - (int) (20 * getResources().getDisplayMetrics().density);
                scrollViewInterchanges.smoothScrollTo(0, Math.max(targetY, 0));
            }

            evidenziaCardTemporaneamente(finalViewTrovata);
        });
    }

    private boolean isStazioneInCostruzione(String stationName) {
        if (stationName == null) return false;

        for (MetroStation s : StationDB.getAllStations()) {
            if (!s.getLine().trim().equalsIgnoreCase(nomeLinea.trim())) continue;
            if (!s.getName().equalsIgnoreCase(stationName.trim())) continue;

            String branch = s.getBranch();
            if (branch != null && branch.toLowerCase().contains("new"))
                return true;
        }
        return false;
    }

    private View trovaScrollParent(View view) {
        ViewGroup parent = (view.getParent() instanceof ViewGroup) ? (ViewGroup) view.getParent() : null;

        while (parent != null) {
            if (parent instanceof NestedScrollView || parent instanceof ScrollView)
                return parent;

            parent = (parent.getParent() instanceof ViewGroup) ? (ViewGroup) parent.getParent() : null;
        }

        return null;
    }

    private Animator highlightAnimator;
    private void evidenziaCardTemporaneamente(View card) {
        if (highlightAnimator != null) highlightAnimator.cancel();

        Drawable backgroundOriginale = card.getBackground();
        int coloreTrasparente = ColorUtils.setAlphaComponent(coloreLinea, 0);
        int coloreEvidenza = ColorUtils.setAlphaComponent(coloreLinea, 60);

        card.setBackgroundColor(coloreTrasparente);
        card.setPivotX(card.getWidth() / 2f);
        card.setPivotY(card.getHeight() / 2f);

        ValueAnimator fadeIn = ValueAnimator.ofObject(new ArgbEvaluator(), coloreTrasparente, coloreEvidenza);
        fadeIn.setDuration(250);
        fadeIn.addUpdateListener(animation -> card.setBackgroundColor((int) animation.getAnimatedValue()));

        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(card, "scaleX", 1f, 1.03f);
        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(card, "scaleY", 1f, 1.03f);
        scaleUpX.setDuration(200);
        scaleUpY.setDuration(200);
        scaleUpX.setInterpolator(new OvershootInterpolator());
        scaleUpY.setInterpolator(new OvershootInterpolator());

        ObjectAnimator scaleDownX = ObjectAnimator.ofFloat(card, "scaleX", 1.03f, 1f);
        ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(card, "scaleY", 1.03f, 1f);
        scaleDownX.setDuration(200);
        scaleDownY.setDuration(200);

        ValueAnimator fadeOut = ValueAnimator.ofObject(new ArgbEvaluator(), coloreEvidenza, coloreTrasparente);
        fadeOut.setDuration(500);
        fadeOut.addUpdateListener(animation -> card.setBackgroundColor((int) animation.getAnimatedValue()));

        AnimatorSet pulseIn = new AnimatorSet();
        pulseIn.playTogether(fadeIn, scaleUpX, scaleUpY);

        AnimatorSet pulseOut = new AnimatorSet();
        pulseOut.playTogether(fadeOut, scaleDownX, scaleDownY);

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playSequentially(pulseIn, pulseOut);
        animatorSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (backgroundOriginale != null) card.setBackground(backgroundOriginale);
                else card.setBackgroundColor(Color.TRANSPARENT);
                card.setScaleX(1f);
                card.setScaleY(1f);
            }
        });

        highlightAnimator = animatorSet;
        animatorSet.start();
    }

    private void apriDettaglioFermata(String nomeStazioneMappa) {
        ActivityUtils.triggerFeedback(this);

        Intent intent = new Intent(this, StopDetailsActivity.class);
        intent.putExtra("NOME_FERMATA", nomeStazioneMappa);
        intent.putExtra("NOME_LINEA", nomeLinea);
        intent.putExtra("FERMATE_CHIUSE", strikeCDNResponse.getstazioniChiuse());
        startActivity(intent);
    }
}