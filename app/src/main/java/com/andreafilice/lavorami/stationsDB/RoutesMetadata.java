package com.andreafilice.lavorami.stationsDB;

import android.content.Context;

import com.andreafilice.lavorami.R;

import org.jetbrains.annotations.NotNull;

public class RoutesMetadata {
    public static String getRouteMetadata(@NotNull Context context, String linea) {
        if (linea == null) return context.getString(R.string.directionsNotAvailable);

        switch (linea.toUpperCase().trim()) {
            case "M1": return "Rho Fieramilano - Pero - Molino Dorino - San Leonardo - Bonola - Uruguay - Lampugnano - QT8 - Lotto - Amendola - Buonarroti - Pagano - Conciliazione - Cadorna FN - Cairoli - Cordusio - Duomo - San Babila - Palestro - Porta Venezia - Lima - Loreto - Pasteur - Rovereto - Turro - Gorla - Precotto - Villa San Giovanni - Sesto Marelli - Sesto Rondò - Sesto 1° Maggio FS - Sesto Restellone - Cinisello Monza - Olmi - Baggio - Parri - Bisceglie - Inganni - Primaticcio - Bande Nere - Gambara - De Angeli - Wagner";
            case "M2": return "Assago Milanofiori Forum - Assago Milanofiori Nord - Piazza Abbiategrasso - Famagosta - Romolo - Porta Genova - S. Agostino - S. Ambrogio - Cadorna FN - Lanza - Moscova - Garibaldi FS - Gioia - Centrale FS - Caiazzo - Loreto - Piola - Lambrate FS - Udine - Cimiano - Crescenzago - Cascina Gobba - Cologno Sud - Cologno Centro - Cologno Nord - Vimodrone - Cascina Burrona - Cernusco Sul Naviglio - Villa Fiorita - Cassina De' Pecchi - Bussero - Villa Pompea - Gorgonzola - Cascina Antonietta - Gessate";
            case "M3": return "San Donato - Rogoredo FS - Porto Di Mare - Corvetto - Brenta - Lodi TIBB - Porta Romana - Crocetta - Missori - Duomo - Montenapoleone - Turati - Repubblica - Centrale FS - Sondrio - Zara - Maciachini - Dergano - Affori Centro - Affori FN - Comasina";
            case "M4": return "Linate Aeroporto - Repetti - Stazione Forlanini - Argonne - Susa - Dateo - Tricolore - San Babila - Sforza - Policlinico - Santa Sofia - Vetra - De Amicis - S. Ambrogio - Coni Zugna - California - Bolivar - Tolstoj - Frattini - Gelsomini - Segneri - San Cristoforo";
            case "M5": return "Monza Brianza - Ospedale San Gerardo - Parco Villa Reale - Trento Trieste - Monza FS - Marsala - Campania - Cinisello Monza - Lincoln - Rondinella Crocetta - Testi Gorky - Bignami - Ponale - Bicocca - Ca' Granda - Istria - Marche - Zara - Isola - Garibaldi FS - Monumentale - Cenisio - Gerusalemme - Domodossola FN - Tre Torri - Portello - Lotto - Segesta - San Siro Ippodromo - San Siro (Stadio)";

            case "H": return "Cascina Gobba M2 - Ospedale San Raffaele";

            case "S1": return "Saronno - Caronno Pertusella - Cesate - Garbagnate Milanese - Bollate - Novate Milanese - Milano Quarto Oggiaro - Milano Bovisa - Milano Lancetti - Milano Porta Garibaldi - Milano Repubblica - Milano Porta Venezia - Milano Dateo - Milano Porta Vittoria - Milano Rogoredo - San Donato Milanese - San Giuliano Milanese - Melegnano - San Zenone al Lambro - Tavazzano - Lodi";
            case "S2": return "Mariano Comenese - Cabiate - Meda - Seveso - Cesano Maderno - Boviso Masciago - Varedo - Palazzolo Milanese - Paderno Dugnano - Cusano - Bruzzano Parco - Milano Affori - Milano Bovisa - Milano Lancetti - Milano porta garibaldi - Milano Repubblica - Milano Porta Venezia - Milano Dateo - Milano porta Vittoria - Milano Rogoredo";
            case "S3": return "Saronno - Caronno Pertusella - Cesate - Garbagnate Milanese - Bollate - Novate Milanese - Milano Quarto Oggiaro - Milano Bovisa - Milano Domodossola - Milano Cadorna";
            case "S4": return "Camnago Lenate - Seveso - Cesano Maderno - Boviso Masciago - Varedo - Palazzolo Milanese - Paderno Dugnano - Cormano Cusano Milanino - Milano Bruzzano - Milano Affori - Milano Bovisa - Milano Domodossola - Milano Cadorna";
            case "S5": return "Varese - Gazzada Schianno Morazzone - Castronno - Albizzate Solbiate - Cavaria - Gallarate - Busto Arsizio - Legnano - Canegrate - Parabiago - Vanzago Pogliano - Rho Fiera Milano - Milano Certosa - Milano Villapizzone - Milano Lancetti - Milano Porta Garibaldi - Milano Repubblica - Milano Porta Venezia - Milano Dateo - Milano Porta Vittoria - Milano Forlanini - Segrate - Pioltello Limito - Vignate - Melzo - Pozzuolo Martesana - Tracella - Cassano d'Adda - Treviglio";
            case "S6": return "Novara - Trecate - Magenta - Corbetta Santo Stefano - Vittuona Arluno - Preganana Milanese - Rho Fiera Milano - Milano Certosa - Milano Villapizzone - Milano Lancetti - Milano Porta Garibaldi - Milano Repubblica - Milano Porta Venezia - Milano Dateo - Milano Porta Vittoria - Milano Forlanini - Segrate - Pioltello Limito - Vignate - Melzo - Pozzuolo Martesana - Tracella - Cassano d'Adda - Treviglio";
            case "S7": return "Lecco - Valmadrera - Civate - Sala al Barro Galbiate - Oggiono - Molteno - Costa Masnaga - Cassano Nibionno Bulciago - Renate Verduggio - Besana - Villa Raverio - Carate Calò - Triuggio ponte albiate - Macherio Canonica - Biassono Lesmo Parco - Buttafava - Villasanta - Monza Sobborghi - Sesto San Giovanni - Milano Greco Pirelli - Milano Porta Garibaldi";
            case "S8": return "Lecco Maggianico - Calolziocorte Olginate - Airuno - Olgiate Molgora Calco Brivio - Cernusco Merate - Osnago - Carnate Usamte - Arcore - Monza - Sesto San Giovanni - Milano Greco Pirelli - Milano Porta Garibaldi";
            case "S9": return "Saronno - Ceriano Laghetto Solaro - Cesano Maderno - Seveso Baruccana - Seregno - Desio - Lissone Muggiò - Monza - Sesto San Giovanni - Milano Greco Pirelli - Milano Lambrate - Milano Forlanini - Milano Scalo Romana - Milano Tibaldi Bocconi - Milano Romolo - Milano San Cristoforo - Corsico - Cesano Boscone - Trezzano sul Naviglio - Gaggiano - Albairate Vermezzo";
            case "S11": return "Como San Giovanni - Como Camerlata - Cucciago - Cantù Cermenate - Carimate - Camnago Lentate - Seregno - Desio - Lissone Muggiò - Monza - Sesto San Giovanni - Milano Greco Pirelli - Milano Porta Garibaldi - Milano Villapizzone - Milano Certosa - Rho Fiera Milano";
            case "S12": return "Milano Bovisa - Milano Lancetti - Milano Porta Garibaldi - Milano Repubblica - Milano Porta Venezia - Milano Dateo - Milano Porta Vittoria - Milano Rogoredo - San Donato Milanese - Borgolombardo - San Giuliano Milanese - Melegnano";
            case "S13": return "Garbagnate Milanese - Bollate Centro - Milano Bovisa - Milano Lancetti - Milano Porta Garibaldi - Milano Repubblica - Milano Porta Venezia - Milano Dateo - Milano Porta Vittoria - Milano Rogoredo - Locate Triulzi - Pieve Emanuele - Villamaggiore - Certosa di Pavia";
            case "S19": return "Milano Rogoredo - Milano Scalo Romana - Milano Tibaldi Bocconi - Milano Romolo - Milano San Cristoforo - Corsico - Cesano Boscone - Trezzano sul Naviglio - Gaggiano - Albairate Vermezzo";
            case "S31": return "Brescia Borgo San Giovanni - Brescia Violino - Castegnato - Paderno Franciacorta - Passirano - Bornato Calino - Borgonato Adro - Provaglio Timoline - Iseo";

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
            case "Z161": return "Saronno FN (Circolare)";
            case "Z163": return "Lazzate - Limbiate (Mombello)";
            case "Z166": return "Seregno FS - Lentate S. Seveso (Copreno)";
            default:
                return context.getString(R.string.directionsNotAvailableFor) + linea;
        }
    }
}
