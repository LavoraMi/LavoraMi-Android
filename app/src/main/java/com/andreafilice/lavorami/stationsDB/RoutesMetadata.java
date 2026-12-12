package com.andreafilice.lavorami.stationsDB;

import android.content.Context;

import com.andreafilice.lavorami.R;

import org.jetbrains.annotations.NotNull;

public class RoutesMetadata {
    public static String getRouteMetadata(@NotNull Context context, String linea) {
        if (linea == null) return context.getString(R.string.directionsNotAvailable);

        switch (linea.toUpperCase().trim()) {
            case "M1": return "Rho Fieramilano - Pero - Molino Dorino - San Leonardo - Bonola - Uruguay - Lampugnano - QT8 - Lotto - Amendola - Buonarroti - Pagano - Conciliazione - Cadorna FN - Cairoli - Cordusio - Duomo - San Babila - Palestro - Porta Venezia - Lima - Loreto - Pasteur - Rovereto - Turro - Gorla - Precotto - Villa San Giovanni - Sesto Marelli - Sesto Rondò - Sesto 1° Maggio FS - Sesto Restellone - Cinisello Monza - Olmi - Baggio - Parri - Bisceglie - Inganni - Primaticcio - Bande Nere - Gambara - De Angeli - Wagner";
            case "M2": return "Assago Milanofiori Forum - Assago Milanofiori Nord - Piazza Abbiategrasso - Famagosta - Romolo - Porta Genova - S.Agostino - S.Ambrogio - Cadorna FN - Lanza - Moscova - Garibaldi FS - Gioia - Centrale FS - Caiazzo - Loreto - Piola - Lambrate FS - Udine - Cimiano - Crescenzago - Cascina Gobba - Cologno Sud - Cologno Centro - Cologno Nord - Vimodrone - Cascina Burrona - Cernusco Sul Naviglio - Villa Fiorita - Cassina De' Pecchi - Bussero - Villa Pompea - Gorgonzola - Cascina Antonietta - Gessate";
            case "M3": return "San Donato - Rogoredo FS - Porto Di Mare - Corvetto - Brenta - Lodi TIBB - Porta Romana - Crocetta - Missori - Duomo - Montenapoleone - Turati - Repubblica - Centrale FS - Sondrio - Zara - Maciachini - Dergano - Affori Centro - Affori FN - Comasina";
            case "M4": return "Linate Aeroporto - Repetti - Stazione Forlanini - Argonne - Susa - Dateo - Tricolore - San Babila - Sforza - Policlinico - Santa Sofia - Vetra - De Amicis - S.Ambrogio - Coni Zugna - California - Bolivar - Tolstoj - Frattini - Gelsomini - Segneri - San Cristoforo";
            case "M5": return "Monza Brianza - Ospedale San Gerardo - Parco Villa Reale - Trento Trieste - Monza FS - Marsala - Campania - Cinisello Monza - Lincoln - Rondinella Crocetta - Testi Gorky - Bignami - Ponale - Bicocca - Ca' Granda - Istria - Marche - Zara - Isola - Garibaldi FS - Monumentale - Cenisio - Gerusalemme - Domodossola FN - Tre Torri - Portello - Lotto - Segesta - San Siro Ippodromo - San Siro (Stadio)";

            case "H": return "Cascina Gobba M2 - Ospedale San Raffaele";

            case "S1": return "Saronno - Caronno Pertusella - Cesate - Garbagnate Milanese - Bollate - Novate Milanese - Milano Quarto Oggiaro - Milano Bovisa - Milano Lancetti - Milano Porta Garibaldi - Milano Repubblica - Milano Porta Venezia - Milano Dateo - Milano Porta Vittoria - Milano Rogoredo - San Donato Milanese - San Giuliano Milanese - Melegnano - San Zenone al Lambro - Tavazzano - Lodi";
            case "S2": return "Mariano Comenese - Cabiate - Meda - Seveso - Cesano Maderno - Boviso Masciago - Varedo - Palazzolo Milanese - Paderno Dugnano - Cusano - Bruzzano Parco - Milano Affori - Milano Bovisa - Milano Lancetti - Milano porta garibaldi - Milano Repubblica - Milano Porta Venezia - Milano Dateo - Milano porta Vittoria - Milano Rogoredo";
            case "S3": return "Saronno - Caronno Pertusella - Cesate - Garbagnate Milanese - Bollate - Novate Milanese - Milano Quarto Oggiaro - Milano Bovisa - Milano Domodossola - Milano Cadorna";
            case "S4": return "Camnago Lenate - Seveso - Cesano Maderno - Boviso Masciago - Varedo - Palazzolo Milanese - Paderno Dugnano - Cormano Cusano Milanino - Milano Bruzzano - Milano Affori - Milano Bovisa - Milano Domodossola - Milano Cadorna";
            case "S5": return "Varese - Gazzada Schianno Morazzone - Castronno - Albizzate Solbiate - Cavaria - Gallarate - Busto Arsizio - Legnano - Canegrate - Parabiago - Vanzago Pogliano - Rho Fiera Milano - Milano Certosa - Milano Villapizzone - Milano Lancetti - Milano Porta Garibaldi - Milano Repubblica - Milano Porta Venezia - Milano Dateo - Milano Porta Vittoria - Milano Forlanini - Segrate - Pioltello Limito - Vignate - Melzo - Pozzuolo Martesana - Tracella - Cassano d'Adda - Treviglio";
            case "S6": return "Novara - Trecate - Magenta - Corbetta Santo Stefano - Vittuona Arluno - Pregnana Milanese - Rho Fiera Milano - Milano Certosa - Milano Villapizzone - Milano Lancetti - Milano Porta Garibaldi - Milano Repubblica - Milano Porta Venezia - Milano Dateo - Milano Porta Vittoria - Milano Forlanini - Segrate - Pioltello Limito - Vignate - Melzo - Pozzuolo Martesana - Tracella - Cassano d'Adda - Treviglio";
            case "S7": return "Lecco - Valmadrera - Civate - Sala al Barro Galbiate - Oggiono - Molteno - Costa Masnaga - Cassano Nibionno Bulciago - Renate Verduggio - Besana - Villa Raverio - Carate Calò - Triuggio ponte albiate - Macherio Canonica - Biassono Lesmo Parco - Buttafava - Villasanta - Monza Sobborghi - Sesto San Giovanni - Milano Greco Pirelli - Milano Porta Garibaldi";
            case "S8": return "Lecco Maggianico - Calolziocorte Olginate - Airuno - Olgiate Molgora Calco Brivio - Cernusco Merate - Osnago - Carnate Usamte - Arcore - Monza - Sesto San Giovanni - Milano Greco Pirelli - Milano Porta Garibaldi";
            case "S9": return "Saronno - Ceriano Laghetto Solaro - Cesano Maderno - Seveso Baruccana - Seregno - Desio - Lissone Muggiò - Monza - Sesto San Giovanni - Milano Greco Pirelli - Milano Lambrate - Milano Forlanini - Milano Scalo Romana - Milano Tibaldi Bocconi - Milano Romolo - Milano San Cristoforo - Corsico - Cesano Boscone - Trezzano sul Naviglio - Gaggiano - Albairate Vermezzo";
            case "S11": return "Como San Giovanni - Como Camerlata - Cucciago - Cantù Cermenate - Carimate - Camnago Lentate - Seregno - Desio - Lissone Muggiò - Monza - Sesto San Giovanni - Milano Greco Pirelli - Milano Porta Garibaldi - Milano Villapizzone - Milano Certosa - Rho Fiera Milano";
            case "S12": return "Milano Bovisa - Milano Lancetti - Milano Porta Garibaldi - Milano Repubblica - Milano Porta Venezia - Milano Dateo - Milano Porta Vittoria - Milano Rogoredo - San Donato Milanese - Borgolombardo - San Giuliano Milanese - Melegnano";
            case "S13": return "Garbagnate Milanese - Bollate Centro - Milano Bovisa - Milano Lancetti - Milano Porta Garibaldi - Milano Repubblica - Milano Porta Venezia - Milano Dateo - Milano Porta Vittoria - Milano Rogoredo - Locate Triulzi - Pieve Emanuele - Villamaggiore - Certosa di Pavia";
            case "S19": return "Milano Rogoredo - Milano Scalo Romana - Milano Tibaldi Bocconi - Milano Romolo - Milano San Cristoforo - Corsico - Cesano Boscone - Trezzano sul Naviglio - Gaggiano - Albairate Vermezzo";
            case "S31": return "Brescia Borgo San Giovanni - Brescia Violino - Castegnato - Paderno Franciacorta - Passirano - Bornato Calino - Borgonato Adro - Provaglio Timoline - Iseo";

            case "R1": return "Bergamo - Seriate - Albano San Alessandro - Montello Gorlago - Chiuduno - Grumello Del Monte - Palazzolo Sull'Oglio - Cologne - Coccaglio - Rovato - Ospitaletto Travagliato - Brescia";
            case "R2": return "Bergamo - Stezzano - Levate - Verdello Dalmine - Arcene - Treviglio";
            case "R3": return "Brescia Borgo San Giovanni - Brescia Violino - Castegnato - Paderno Franciacorta - Passirano - Bornato Calino - Borgonato Adro - Provaglio Timoline - Iseo - Pilzone - Sulzano - Sale Marasino - Marone Zone - Vello - Toline - Pisogne - Pian Camuno Gratacasolo - Darfo Corna - Boario Terme - Pian di Borno - Cogno Esine - Cividate Malegno - Breno - Ceto Cerveno - Capo Di Ponte - Cedegolo - Malonno - Sonico - Edolo";
            case "R4": return "Brescia - Ospitaletto Travagliato - Rovato - Chiari - Cividate Calcio - Romano - Morengo Bariano - Vidalengo - Treviglio - Cassano d'Adda - Trecella - Pozzuolo Martesana - Melzo - Vignate - Pioltello Limito - Milano Lambrate - Milano Greco Pirelli";
            case "R5": return "Brescia - Folzano - Bagnolo Mella - Manerbio - Verolanuova - Robecco Pontevico - Olmeneta - Cremona";
            case "R6": return "Treviglio - Caravaggio - Capralba - Casaletto Vaprio - Crema - Madignano - Castelleone - Soresina - Casalbuttano - Olmeneta - Cremona";
            case "R7": return "Lecco - Lecco Maggianico - Vercurago S.Girolamo - Calolziocorte Olginate - Cisano Caprino Bergamasco - Pontida - Ambivere Mapello - Ponte San Pietro - Bergamo";
            case "R8": return "Brescia - Folzano - Montirone - Ghedi - Viadana Bresciana - Calvisano - Visano - Remedello Sopra - Remedello Sotto - Asola - Canneto Sull'Oglio - Piadena - San Giovanni In Croce - Casalmaggiore - Mezzano Rondani - Colorno - Torrile San Polo - Parma";
            case "R9": return "Rovato FN - Rovato Città - Cazzago S.Martino - Bornato Calino - Borgonato Adro - Provaglio Timoline - Iseo";
            case "R11": return "Colico - Dubino - Verceia - Novate Mezzola - Samolaco - San Cassiano Valchiavenna - Prata Camportaccio - Chiavenna";
            case "R12": return "Sondrio - Poggiridenti Trevisio Piateda - Ponte in Valtellina - Chiuro - San Giacomo di Teglio - Tresenda Aprica Teglio - Bianzone - Villa Di Tirano - Tirano";
            case "R13": return "Lecco - Abbadia Lariana - Mandello del Lario - Olcio - Lierna - Fiumelatte - Varenna Esino - Bellano Tartavalle Terme - Dervio - Dorio - Piona - Colico - Delebio - Cosio Traona - Morbegno - Talamona - Ardenno Masino - San Pietro Berbenno - Castione Andeveno - Sondrio";
            case "R14": return "Bergamo Ospedale - Ponte San Pietro - Terno D'Isola - Calusco - Paderno Robbiate - Carnate Usmate - Arcore - Monza - Sesto S.Giovanni - Milano Greco Pirelli - Milano Porta Garibaldi";
            case "R15": return "Seregno - Macherio Sovico - Lesmo - Carnate Usmate";
            case "R16": return "Asso - Canzo - Caslino D'Erba - Pontelambro Castelmarte - Erba - Merone - Lambrugo Lurago D'Erba - Inverigo - Arosio - Carugo Giussano - Mariano Comense - Cabiate - Meda - Seveso - Cesano Maderno - Milano Affori - Milano Bovisa - Milano Domodossola - Milano Cadorna";
            case "R17": return "Como Lago - Como Borghi - Como Camerlata - Grandate Breccia - Portichetto Luisago - Fino Mornasco - Cadorago - Calsino Al Piano - Lomazzo - Rovellasca Manera - Rovello Porro - Saronno - Milano Bovisa - Milano Domodossola - Milano Cadorna";
            case "R18": return "Como S.Giovanni - Como Camerlata - Albate Trecallo - Cantù - Brenna Alzate - Anzano del Parco - Merone - Moiana - Casletto Rogeno - Molteno - Oggiono - Sala Al Barro Galbiate - Civate - Valmadrera - Lecco";
            case "R21": return "Luino - Porto Valtraglia - Calde' - Laveno Mombello - Sangiano - Besozzo - Travedona Biandronno - Ternate Varano Borghi - Mornago Cimbro - Besnate - Gallarate - Busto Arsizio - Legnano - Canegrate - Parabiago - Rho Fiera Milano - Milano Porta Garibaldi";
            case "R22": return "Laveno Mombello Lago - Cittiglio - Gemonio - Cocquio Trevisago - Gavirate - Barasso Comerio - Morosolo Casciago - Varese Casbeno - Varese Nord - Malnate - Vedano Olona - Venegono Superiore Castiglione - Venegono Inferiore - Tradate - Abbiate Guazzone - Locate Varesino Carbonate - Mozzate - Cislago - Gerenzano Turate - Saronno - Milano Bovisa - Milano Domodossola - Milano Cadorna";
            case "R23": return "Domodossola - Vogogna Ossola - Premosello Chiovenda - Cuzzago - Mergozzo - Verbania Pallanza - Baveno - Stresa - Belgirate - Lesa - Meina - Arona - Dormelletto - Sesto Calende - Vergiate - Somma Lombardo - Casorate Sempione - Gallarate - Busto Arsizio - Legnano - Rho Fiera Milano - Milano Porta Garibaldi";
            case "R24": return "Laveno Mombello - Leggiuno Monvalle - Ispra - Taino Angera - Sesto Calende";
            case "R25": return "Novara - Garbagna - Vespolate - Borgo Lavezzaro - Albonese - Mortara";
            case "R27": return "Novara Nord - Galliate - Galliate Parco del Ticino - Turbigo - Castano Primo - Vanzaghello Magnago - Busto Arsizio Nord - Castellanza - Rescaldina - Saronno - Milano Bovisa - Milano Domodossola - Milano Cadorna";
            case "R31": return "Milano Rogoredo - Milano Scalo Romana - Milano Tibaldi Bocconi - Milano Romolo - Milano S.Cristoforo - Albairate Vermezzo - Abbiategrasso - Vigevano - Parona Lomellina - Mortara";
            case "R32": return "Mortara - Olevano - Valle Lomellina - Sartirana - Torreberetti - Valenza - Valmadonna - Alessandria";
            case "R33": return "Pavia - San Martino Cava - Bressana Bottarone - Pizzale Lungavilla - Voghera";
            case "R34": return "Milano Porta Garibaldi - Milano Lambrate - Milano Rogoredo - Pavia - San Martino Cava - Bressana Bottarone - Bressana Argine - Pinarolo Po - Barbianello - Broni - Stradella";
            case "R35": return "Pavia - Sairano - Sairano Zinasco - Zinasco Nuovo - Pieve Albignola - Sannazzaro - Ferrera Lomellina - Lomello - Mede - Torreberetti - Valenza - Valmadonna - Alessandria";
            case "R36": return "Pavia - Cava Carbonara - Villanova D'Ardenghi - Gropello Cairoli - Garlasco - Tromello - Gambolò Remondò - Mortara - Nicorvo - Robbio - Palestro - Vercelli";
            case "R37": return "Pavia Porta Garibaldi - Motta S.Damiano - Albuzzano - Belgioioso - Corteolona - Santa Cristina e Bissone - Miradolo Terme - Chignolo Po - Lambrinia - Orio Litta - Ospedaletto Lodigiano - Casalpusterlengo - Codogno";
            case "R38": return "Piacenza - Santo Stefano Lodigiano - Codogno - Casalpusterlengo - Secugnago - Lodi - Milano Rogoredo - Milano Forlanini - Milano Lambrate - Milano Greco Pirelli";
            case "R39": return "Codogno - Maleo - Pizzighettone - Ponte D'Adda - Acquanegra Cremonese - Cava Tigozzi - Cremona";
            case "R40": return "Cremona - Villetta Malagnino - Gazzo Pieve S.Giacomo - Torre De' Picenardi - Piadena - Bozzolo - Marcaria - San Michele In Bosco - Ospitaletto Mantovano - Castellucchio - Mantova";
            case "R41": return "Voghera - Casteggio - Santa Giuletta - Broni - Stradella - Arena Po - Castel S.Giovanni - Sarmato - Rottofreno - San Nicolò - Piacenza";

            case "RE1": return "Laveno Mombello Lago - Cittiglio - Gemonio - Cocquio Trevisago - Gavirate - Barasso Comerio - Morosolo Casciago - Varese Casbeno - Varese Nord - Malnate - Tradate - Saronno - Milano Bovisa - Milano Domodossola - Milano Cadorna";
            case "RE2": return "Milano Porta Garibaldi - Milano Villapizzone - Milano Centrale - Milano Lambrate - Pioltello Limito - Treviglio Ovest - Verdello Dalmine - Bergamo";
            case "RE3": return "Brescia - Bornato Calino - Iseo - Sulzano - Sale Marasino - Marone Zone - Pisogne - Darfo Corna - Boario Terme - Breno - Capo Di Ponte - Cedegolo - Malonno - Edolo";
            case "RE4": return "Domodossola - Verbania Pallanza - Stresa - Arona - Sesto Calende - Gallarate - Busto Arsizio - Rho Fiera Milano - Milano Centrale";
            case "RE5": return "Porto Ceresio - Bisuschio Viggiù - Arcisate - Induno Olona - Varese - Gallarate - Busto Arsizio - Legnano - Rho Fiera Milano - Milano Porta Garibaldi";
            case "RE6": return "Verona Porta Nuova - Peschiera del Garda - Desenzano del Garda - Brescia - Rovato - Chiari - Romano - Treviglio - Pioltello Limito - Milano Lambrate - Milano Centrale";
            case "RE7": return "Como Lago - Como Borghi - Como Camerlata - Grandate Breccia - Lomazzo - Saronno - Milano Bovisa - Milano Domodossola - Milano Cadorna";
            case "RE8": return "Milano Centrale - Monza - Lecco - Mandello del Lario - Varenna Esino - Bellano Tartavalle Terme - Colico - Morbegno - Sondrio - Tresenda Aprica Teglio - Tirano";
            case "RE11": return "Mantova - Castellucchio - Marcaria - Bozzolo - Piadena - Cremona - Ponte D'Adda - Codogno - Lodi - Milano Rogoredo - Milano Lambrate - Milano Centrale";
            case "RE13": return "Milano Centrale - Milano Lambrate - Milano Rogoredo - Pavia - Pizzale Lungavilla - Voghera - Tortona - Alessandria - Asti - Pozzolo Formigaro - Novi Ligure - Arquata Scrivia";

            case "MXP1": return "Gallarate - Aeroporto di  Malpensa T2, Malpensa Aeroporto - Malpensa T1 - Ferno Lonate Pozzolo - Busto arsizio - Castellanza - Rescaldina - Saronno - milano bovisa - milano porta garibladi - Milano Centrale";
            case "MXP2": return "Aeroporto di Malpensa T2, Malpensa Aeroporto - Malpensa T1 - Busto Arsizio - Saronno - Milano Bovisa - Milano Domodossola - Milano Cadorna";

            case "S10": return "Como Camerlata - Como S.Giovanni - Chiasso - Balerna - Mendrisio - Mendrisio San Martino, Mendrisio S.Martino - Capolago Riva S.Vitale - Maroggia Melano - Melide - Lugano Paradiso - Lugano - Giubiasco - Bellinzona - Castione Arbedo - Biasca - Bodio - Lavorgo - Faido - Ambrì Piotta - Airolo";
            case "S20": return "Locarno - Minusio - Tenero - Gordola - Riazzino - Cadenazzo - San Antonino - Giubiasco - Bellinzona - Castione Arbedo";
            case "S30": return "Bellinzona - Giubiasco - San Antonino - Cadenazzo - Quartino - Magadino Vira - San Nazzaro - Gerra - Ranzo S.Abbondio - Pino Tronzano - Maccagno - Colmegna - Luino - Porto Valtraglia - Calde' - Laveno Mombello - Sangiano - Besozzo - Travedona Biandronno - Ternate Varano Borghi - Mornago Cimbro - Besnate - Gallarate";
            case "S40": return "Varese - Induno Olona - Arcisate - Cantello Gaggiolo - Stabio - Mendrisio - Balerna - Chiasso - Como S.Giovanni";
            case "S50": return "Malpensa Aeroporto T2 - Malpensa Aeroporto Terminal 1 - Ferno Lonate Pozzolo - Busto Arsizio Nord - Busto Arsizio - Gallarate - Varese - Induno Olona - Arcisate - Cantello Gaggiolo - Stabio - Mendrisio - Mendrisio S.Martino - Capolago Riva S.Vitale - Maroggia Melano - Melide - Lugano Paradiso - Lugano - Bellinzona - Castione Arbedo - Biasca - Bodio - Lavorgo - Faido - Ambrì Piotta - Airolo";
            case "S90": return "Mendrisio - Mendrisio S.Martino - Capolago Riva S.Vitale - Maroggia Melano - Melide - Lugano Paradiso - Lugano - Lamone Cadempino - Taverne Torricella - Mezzovico - Rivera Bironico - Giubiasco - Bellinzona";
            case "RE80": return "Milano Centrale - Monza - Seregno - Como S.Giovanni - Chiasso - Balerna - Mendrisio - Mendrisio S.Martino - Capolago Riva S.Vitale - Maroggia Melano - Melide - Lugano Paradiso - Lugano - San Antonino - Cadenazzo - Riazzino - Gordola - Tenero - Minusio - Locarno";

            case "1": return "Roserio (Ospedale Sacco) - Via Grassi - L.Go Boccioni - Via Mambretti - Via Palizzi Via Mambretti - Certosa - viale Espinasse Via Palizzi - piazzale Santorre Di Santarosa - viale Espinasse Via Nuvolone - viale Espinasse Via Casella - viale Espinasse piazzale Accursio - viale Certosa Via Grosotto - viale Certosa viale Serra - Piazza Firenze - corso Sempione Via E. Filiberto - corso Sempione Via Arona - Domodossola FN M5 - corso Sempione Via Procaccini - corso Sempione Via Villasanta - corso Sempione Via Canova - Arco Della Pace - Via Pagano Via Canova - L.Go Quinto Alpini - Via Venti Settembre - Piazza Virgilio - Cadorna M1 M2 - Foro Buonaparte Via Ricasoli - Cairoli M1 - Via Cusani - Cordusio M1 - Via Grossi - Teatro Alla Scala - Montenapoleone M3 - Via Manzoni Via Pisoni - Piazza Cavour - Turati M3 - Repubblica M3 - viale Vittorio Veneto - viale Tunisia - Piazza Cincinnato - Via Vitruvio - Via Settembrini - Caiazzo M2 - viale Brianza - Via Venini Via Battaglia - Via Venini Via Sauli - Piazza Morbegno - Greco Rovereto";
            case "2": return "Bausan - Via Imbriani Via Scalvini - piazzale Nigra - Lancetti - Via Bernina - Via Farini viale Stelvio - Via Farini Via Alserio - Via Farini Via Valtellina - Via Farini Via Ferrari - piazzale Baiamonti - viale Montello - Piazza Lega Lombarda - Arena - Lanza M2 - Via Cusani - Cordusio M1 - Duomo M1 M3 - Via Torino Via Palla - Via Torino Via S.Maria Valle - Carrobbio - De Amicis M4 - piazzale Cantore - porta Genova M2 - Via Valenza Alzaia Nav. Grande - Ripa Di porta Ticinese Via Lombardini - Ripa Di porta Ticinese Via D'Adda - Ponte Guido Crepax - Via L. Il Moro Via Pestalozzi - Via L. Il Moro, 25 - Via L. Il Moro Cavalcavia Don Milani - Via L. Il Moro Via Guintellino - piazzale Negrelli";
            case "3": return "Gratosoglio - Via Dei Missaglia Via Baroni - Via Dei Missaglia (Scuola Santarosa) - Via Dei Missaglia Via Saponaro - Via Dei Missaglia Via De Ruggiero - Via Dei Missaglia (Isola Anita) - Via Dei Missaglia Via S.Abbondio - Via Dei Missaglia Via Boifava - Piazza Abbiategrasso M2 - Via Montegani Via Neera - Via Montegani Via Palmieri - Via Montegani viale Da Cermenate - Via Meda Via Spaventa - viale Tibaldi Via Meda - L.Go Mahler - corso S.Gottardo Via Lagrange - Piazza XXIV Maggio - Piazza S.Eustorgio - Colonne Di S.Lorenzo - Carrobbio - Via Torino Via S.Maria Valle - Via Torino Via Palla - Duomo M1 M3";
            case "4": return "Via Ricasoli - Cairoli M1 - Lanza M2 - Arena - Piazza Lega Lombarda - viale Montello - piazzale Baiamonti - Via Farini Via Ferrari - Via Farini Via Valtellina - Via Farini Via Alserio - Via Farini viale Stelvio - Maciachini M3 - Valassina - Nizza - Niguarda (Ospedale) - Girola - Niguarda Centro - Niguarda Nord - Cascina California - Niguarda (Parco Nord)";
            case "5": return "Niguarda (Ospedale) - viale Ca' Granda Via Cherasco - viale Ca' Granda Via Val Furva - viale Ca' Granda viale Suzzani - Ca' Granda M5 - viale Testi Via Dolcebuono - Istria M5 - viale Zara Via Laurana - Marche M5 - Piazza Carbonari - viale Lunigiana Via Gioia - viale Lunigiana - Stazione Centrale Via Tonale - Stazione Centrale M2 M3 - Stazione Centrale Piazza Duca D'Aosta M2 M3 - Via Vitruvio - Piazza Cincinnato - viale Tunisia - porta Venezia viale Tunisia - Piazza Otto Novembre - Piazza Adelaide di Savoia - Piazza Ascoli - Piazza Aspari - Piazza Ferravilla - Via B. Angelico Via Colombo - Via B. Angelico Via Aselli - Via Amadeo Via Paladini - Via Amadeo Via S.Benigno - Ortica";
            case "7": return "piazzale Lagosta - Zara M3 M5 - Marche M5 - viale Zara Via Laurana - Istria M5 - viale Testi Via Dolcebuono - Ca' Granda M5 - viale Testi Via Pianell - viale Testi Via S.Marcellina - Via Pulci viale Sarca - Università Bicocca Scienza - Stazione Greco Pirelli - Arcimboldi Ateneo Nuovo - L.Go Mattei - Precotto M1 - Tremelloni - Via Tremelloni Via Anassagora - Via Tremelloni Via Gassman - Via Tremelloni Via Tognazzi - Via Adriano Via Lussu - Via Adriano Via Vipiteno";
            case "9": return "Stazione Centrale M2 M3 - Via Filzi Via Pirelli - Via Filzi Via Adda - Piazza S.Gioachimo - viale Monte Santo - Repubblica M3 - viale Vittorio Veneto - porta Venezia M1 - viale Piave - Tricolore M4 - viale Premuda - Piazza 5 Giornate - viale Monte Nero Via Spartaco - viale Monte Nero Via Bergamo - viale Monte Nero Via Pier Lombardo - porta Romana M3 - viale Sabotino - Via Ripamonti viale Sabotino - viale Bligny - Via Bocconi - porta Lodovica - viale Col Di Lana - Piazza XXIV Maggio - Via Vigevano viale Gorizia - piazzale Cantore - porta Genova M2";
            case "10": return "viale Lunigiana - Via Schiaparelli Via P.te Seveso - Stazione Centrale Via Tonale - Stazione Centrale M2 M3 - Via Filzi Via Pirelli - Via Filzi Via Adda - Piazza S.Gioachimo - viale Monte Santo - piazzale Principessa Clotilde (Osp. Fatebenefratelli) - viale Monte Grappa Via Gioia - Stazione Garibaldi M2 M5 - Via Farini Via Ferrari - Monumentale M5 - piazzale Cim. Monumentale Via Bramante - Via Procaccini Via Nono - Via Procaccini Via Lomazzo - Piazza Gramsci - corso Sempione Via Procaccini - corso Sempione Via Villasanta - corso Sempione Via Canova - Arco Della Pace - Via Pagano Via Canova - L.Go Quinto Alpini - Via Ariosto - Conciliazione M1 - piazzale Baracca - viale S.Michele Del Carso Piazza De Meis - piazzale Aquileia - Coni Zugna M4 - viale Coni Zugna Via Solari - piazzale Cantore - porta Genova M2 - Via Vigevano Via Corsico - Via Vigevano viale Gorizia - Piazza XXIV Maggio";
            case "12": return "Roserio (Ospedale Sacco) - Via Grassi - L.Go Boccioni - Via Mambretti - Via Palizzi Via Mambretti - Certosa - viale Espinasse Via Palizzi - piazzale Santorre Di Santarosa - Via C. Marcello Via M.Te Altissimo - Via C. Marcello (Villapizzone) - Via C. Marcello Via Ferrario - Piazza Castelli - Via Mac Mahon Via Bramantino - Via Mac Mahon Via Artieri - Via Mac Mahon viale M.Te Ceneri - Via Mac Mahon Via Caracciolo - Via Mac Mahon Via P. Eugenio - Piazza Diocleziano - Via Cenisio Via Induno - Cenisio M5 - piazzale Cim. Monumentale Via Bramante - Via Bramante Via Sarpi - Piazza Lega Lombarda - Arena - Lanza M2 - Via Cusani - Cordusio M1 - Duomo M1 M3 - Missori M3 - Via Larga - L.Go Augusto - Palazzo Di Giustizia - corso porta Vittoria (Camera Del Lavoro) - Piazza 5 Giornate - Piazza S.Maria Del Suffragio - Via Cadore corso Ventidue Marzo - Piazza Emilia - Via Arconati - piazzale Martini - viale Molise";
            case "14": return "piazzale Cimitero Maggiore - viale Certosa Via Giorgini - viale Certosa Via Cormons - viale Certosa Via Gradisca - viale Certosa Via Tibullo - viale Certosa Via Giannini - viale Certosa Via Casella - piazzale Accursio - viale Certosa Via Grosotto - viale Certosa viale Serra - Piazza Firenze - Piazza Caneva - Piazza Diocleziano - Via Cenisio Via Induno - Cenisio M5 - piazzale Cim. Monumentale Via Bramante - Via Bramante Via Sarpi - Piazza Lega Lombarda - Arena - Lanza M2 - Via Cusani - Cordusio M1 - Duomo M1 M3 - Via Torino Via Palla - Via Torino Via S.Maria Valle - Carrobbio - De Amicis M4 - piazzale Cantore - viale Coni Zugna Via Solari - Via Montevideo - Piazza Del Rosario - Via Solari Via Stendhal - Piazza Napoli - Via Giambellino Via Tolstoj - Via Giambellino Via Vignoli - Via Brunelleschi - Via Giambellino Via Curio Dentato - L.Go Gelsomini L.Go Giambellino - Via Giambellino Via Odazio - S.Cristoforo M4 - Via Gonin Via Giordani - Via Gonin Via M Di Lorenteggio - Lorenteggio";
            case "15": return "Rozzano (Via G. Rossa) - Rozzano Togliatti - Rozzano Municipio - Rozzano Lombardia - Rozzano Romagna - viale Romagna (Rozzano) - Via Grandi Via Buozzi (Rozzano) - Via Curiel Viale Isonzo (Rozzano) - Via Curiel Via Lambro (Rozzano) - Via Curiel Via Maggi (Rozzano) - Via dei Missaglia Via Baroni - Via dei Missaglia (Scuola Santarosa) - Via Dei Missaglia Via Saponaro - Via Dei Missaglia Via De Ruggiero - Via Dei Missaglia (Isola Anita) - Via Dei Missaglia Via S.Abbondio - Via Dei Missaglia Via Boifava - Piazza Abbiategrasso M2 - Medeghino - Agrippa - Volvinio - G. Da Cermenate - Pezzotti - Tibaldi - Giambologna - Castelbarco - porta Lodovica - corso Italia Via Lusardi - S.Sofia M4 - corso Italia (Missori M3) - Duomo M1 M3";
            case "16": return "Via Monte Velino - Via Del Turchino Via Maspero - piazzale Cuoco - Piazza Salgari - Via Tito Livio - viale Umbria Via Comelico - Via Comelico - Via Cadore Via Bergamo - Via Bergamo - viale Monte Nero Via Bergamo - Via Lamarmora - Via Lamarmora Via Commenda - Crocetta M3 - Sforza Policlinico M4 - Missori M3 - Duomo M1 M3 - Via Orefici Piazza Cordusio - Cordusio M1 - Via Meravigli - L.Go D'Ancona - S.Maria Delle Grazie (Cenacolo Vinciano) - piazzale Baracca - corso Vercelli L.Go Settimio Severo - corso Vercelli Via Cherubini - Piazza Piemonte - De Angeli M1 - Via Faruffini Via Correggio - piazzale Brescia (Osp. San Luca) - Via Dolci Via Ricciarelli - Piazza M.Te Falterona - Segesta M5 - Piazza Esquilino - San Siro Ippodromo M5 - Piazza Axum (Stadio Meazza) - San Siro Stadio M5";
            case "19": return "Piazza Castelli - Via Mac Mahon Via Bramantino - Via Mac Mahon Via Artieri - Piazza Prealpi - Via Da Panicale - Via Bartolini viale M.Te Ceneri - Piazza Firenze - corso Sempione Via E. Filiberto - corso Sempione Via Arona - Domodossola FN M5 - viale Boezio - Piazza Sei Febbraio - Via Monti Via Savoia Cavalleria - L.Go Quinto Alpini - Via Venti Settembre - Piazza Virgilio - L.Go D'Ancona - corso Magenta Via Nirone - Via Meravigli - Cordusio M1 - Duomo M1 M3 - Missori M3 - Via Larga - L.Go Augusto - Palazzo di Giustizia - corso porta Vittoria (Camera del Lavoro) - Piazza 5 Giornate - viale Premuda - Tricolore M4 - viale Piave - Via Bixio - Piazza Adelaide Di Savoia - Piazza Ascoli - Piazza Carlo Erba - viale Romagna Via Pascoli - Via Pascoli Piazza L. Da Vinci - Piazza Leonardo Da Vinci (Politecnico) - Via Bassini Via Ponzio - Via Bassini Via Golgi - Via Valvassori Peroni - Stazione Lambrate M2";
            case "24": return "Piazza Fontana - Missori M3 - Sforza Policlinico M4 - Crocetta M3 - corso porta Vigentina - Via Ripamonti viale Sabotino - Via Ripamonti Via Bellezza - viale Isonzo Via Ripamonti - Via Ripamonti Via Lorenzini - Via Ripamonti Via Rutilia - Via Ripamonti Via Quaranta - Via Ripamonti Via Dell'Assunta - Via Ripamonti Via Noto - Via Ripamonti Via Val Di Sole - Via Ripamonti Via Chopin - Vigentino - IEO";
            case "27": return "viale Ungheria - viale Ungheria, 20 - viale Ungheria L.Go Gonzaga Ice Hockey Arena - viale Ungheria Via Mecenate - Via Mecenate Via Quintiliano - Via Mecenate Via Fantoli - Via Mecenate Via Zante - Via Mecenate Via Maderna - Piazza Ovidio - Repetti M4 - Stazione Forlanini M4 - viale Corsica Via Lomellina - viale Corsica Via Battistotti Sassi - viale Campania viale Corsica - Piazza Grandi - Piazza Emilia - Via Cadore corso Ventidue Marzo - Piazza S.Maria Del Suffragio - Piazza 5 Giornate - corso porta Vittoria (Camera del Lavoro) - Palazzo Di Giustizia - L.Go Augusto - Piazza Fontana";
            case "31": return "Bicocca M5 - viale Testi Via La Farina - viale Testi Via S.Glicerio - Ponale M5 - Bignami M5 - Parco Nord (Torretta) - Parco Nord Clerici (Sesto S.G.) - Parco Nord (Ist. Tecnico)(Cinisello B.) - Parco Nord (Osp. Bassini)(Cinisello B.) - Gorky Monfalcone (Cinisello B.) - Libertà (Cinisello B.) - Gramsci (Cinisello B.) - Villa Ghirlanda (Cinisello B.) - Monte Ortigara (Cinisello B.) - Cinisello (Primo Maggio)";
            case "33": return "Rimembranze Di Lambrate - Via Valvassori Peroni - Via Bassini Via Golgi - Via Bassini Via Ponzio - Piazza Leonardo Da Vinci (Politecnico) - Via Pascoli Piazza L. Da Vinci - Piazza Carlo Erba - Piazza Ascoli - Piazza Adelaide Di Savoia - Piazza Otto Novembre - porta Venezia viale Tunisia - viale Vittorio Veneto - Repubblica M3 - viale Monte Santo - piazzale Principessa Clotilde (Osp. FateBeneFratelli) - viale Monte Grappa Via Gioia - Stazione Garibaldi M2 M5 - Via Farini Via Ferrari - Via Ugo Bassi - Via Porro Lambertenghi - piazzale Lagosta";

            case "90": return "Lotto M1 M5 - piazzale Zavattari - viale Murillo Via Ricciarelli - piazzale Brescia Osp. San Luca - piazzale Brescia - piazzale Ghirlandaio - viale Bezzi Via Marostica - piazzale Tripoli - viale Misurata - Bolivar M4 - Piazza Napoli - piazzale Delle Milizie viale Troya - Ponte Guido Crepax - viale Cassala - Romolo M2 - Piazza Belfanti - viale Liguria - viale Tibaldi Via Meda - Tibaldi - viale Toscana Stazione Tibaldi - viale Toscana Via Vittadini - viale Isonzo Via Ripamonti - Piazza Trento - Lodi M3";
            case "91": return "Lodi M3 - viale Umbria Lodi M3 - viale Umbria Via Muratori - Via Tertulliano Via Lattanzio - Via Tertulliano Via Decembrio - Piazza Salgari - piazzale Cuoco - viale Molise Via Cadibona - viale Molise - Porta Vittoria - viale Campania viale Corsica - viale Campania Via Archimede - Susa M4 - Piazza Ferravilla - L.Go Rio De Janeiro - viale Romagna Via Pascoli - viale Romagna Piola M2 - viale Gran Sasso Piola M2 - viale Gran Sasso Via Garofalo - Loreto M1 M2 - viale Andrea Doria - Caiazzo M2 - Piazza Luigi Di Savoia - Stazione Centrale Via Tonale - Sondrio M3 - viale Sauro Via Oldofredi - Zara M3 M5 - viale Stelvio Via Lario - Via Farini viale Stelvio - Via Bernina - viale Jenner - piazzale Nigra - piazzale Lugano - Via Mac Mahon viale M.Te Ceneri - Via Bartolini viale M.Te Ceneri - viale Certosa viale Serra - viale Serra Via Traiano - viale Serra viale Scarampo - Piazza Stuparich - Lotto M1 M5";
            case "92": return "Lodi M3 - viale Umbria Lodi M3 - viale Umbria Via Muratori - viale Umbria Via Comelico - Via Maestri Campionesi - Via Arconati - Piazza Emilia - viale Piceno - Dateo M4 - viale Dei Mille Piazza Novelli - Piazza Ascoli - viale Abruzzi Via Plinio - piazzale Bacone - Via Piccini viale Abruzzi - piazzale Loreto Via Pergolesi - Caiazzo M2 - Piazza Luigi Di Savoia - Stazione Centrale Via Tonale - Sondrio M3 - viale Sauro Via Oldofredi - Zara M3 M5 - viale Stelvio Via Lario - Via Farini viale Stelvio - Via Bernina - Lancetti FS - piazzale Nigra - Via Imbriani Via Scalvini - Bausan - Via Broglio Via Varè - Via Varè (Bovisa FN)";
            case "93": return "viale Omero - viale Omero Via Barabino - piazzale Gabriele Rosa - viale Martini - Corvetto M3 - piazzale Bologna - viale Puglie - piazzale Cuoco - viale Molise Via Cadibona - viale Molise - Porta Vittoria - viale Campania viale Corsica - Via Sismondi viale Campania - Via Lomellina Via Sismondi - Argonne M4 - Via B. Angelico Via Aselli - piazzale Gorini Istituto Dei Tumori - Via Celora Istituto Besta - Via Bassini Via Ponzio - Via Bassini Via Golgi - Via Valvassori Peroni - Lambrate FS M2";

            case "Z601": return "Ospedale di Legnano - Lainate - Milano Molino dorino M1 - Nerviano - Parabiago - Pero - Pogliano Milanese - Rho - San Vittore Olona, s.vittore olona";
            case "Z602": return "Cerro Maggiore - Legnano - Milano Certosa - Parco Sempione - Milano Cadorna - San Vittore Olona, S.Vittore olona";
            case "Z603": return "Nerviano - S.Vittore - Parabiago - Nerviano - Milano Certosa - Milano Cadorna";
            case "Z6C3": return "San Vittore Olona, S.Vittore Olona - Cerro Maggiore - Nerviano - Milano Certosa - Milano Cadorna";
            case "Z606": return "Cerro Maggiore - Lainate - Legnano - Milano Molino Dorino M1 - nerviano - Rho - Pero - Pogliano Milanese";
            case "Z611": return "S.Giorgio su Legnano - Canegrate - Parabiago";
            case "Z612": return "Legnano - Lainate - Cerro Maggiore - Nerviano -  Arese (Il CENTRO)";
            case "Z616": return "Pregnana Milanese - Rho FS";
            case "Z617": return "Origgio - Lainate - Molino Dorino M1";
            case "Z618": return "Rho FS - Arluno - Pogliano Milanese - Vanzago";
            case "Z619": return "Lainate - Parabiago - Nerviano - Plesso IST Maggiolini - cerro maggiore - S.vittore Olona";
            case "Z620": return "Magenta - Corbetta - Vittuone - Sedriano - Bareggio - Cornaredo - San Pietro, S.Pietro all'Olmo - Settimo Milanese - Molino Dorino M1";
            case "Z621": return "Cuggiono - Ossona - Santo Stefano Ticino, S.Stefano Ticino - Molino Dorino M1";
            case "Z622": return "Cuggiono - Inveruno - Ossona - Arluno - Vittuone - Sedriano - Bareggio - Cornaredo";
            case "Z625": return "Busto Arsizio - Dairago - Busto Garolfo - Villa Cortese";
            case "Z627": return "Castano Primo - Buscate - Cuggiono - Inveruno - Arconate - Busto Garolfo - Dairago - Villa Cortese - S.Giorgio su Legnano";
            case "Z636": return "Nosate - Turbigo - Castano Primo - Vanzaghello - Magnano - Busto Arsizio - Ospedale di Legnano";
            case "Z641": return "Castano Primo - Nosate - Turbigo - Robecchetto con induno - Cuggiono - Bernate Ticino - Boffalora sopra ticino - Magenta FS";
            case "Z642": return "Magenta - Corbetta - Santo Stefano Ticino, S.Stefano - Arluno - Ossona - Casorezzo - Busto Garolfo - Villa Coretese - S.Giorgio su Legnano";
            case "Z643": return "Vittuone - Arluno - Ossona - Casorezzo - Parabiago - Canegrate - Legnano - Villa Cortese";
            case "Z644": return "Arconate - Busto garolfo - Parabiago";
            case "Z646": return "Castano Primo - Buscate - cuggiono - Inveruno - Mesero - Marcallo con casone - Magenta FS";
            case "Z647": return "Cornaredo - Arconate - Arluno - Buscate - Busto Garolfo - Casorezzo - cuggiono - inveruno - ossona - pregnana milanese - Castano Primo";
            case "Z649": return "Busto Garolfo - Casorezzo - Ossona - Arluno - Pregnana Milanese - Cornaredo - settimo milanese - Molino Dorino M1";

            case "Z301": return "Milano Lampugnano M1 - Dalminate - A4 Capriate - Trezzano D'adda - Cavenago Brianza, Cavenago di brianza- Agrate - Cinisello Balsamo - Sesto San Giovanni, Sesto S.giovanni - Sesto FS M1 - Bergamo";
            case "Z304": return "Cologno Nord M2 - Moncucco, S.Maurizio al lambro - Brugherio";
            case "Z305": return "Cologno Nord M2 - Brugherio - Carugate - Villa Fiorita M2";
            case "Z307": return "Cologno Nord, cologno M2 - Agrate brianza - Burago Molgora - Vimercate";
            case "Z309": return "Cassano D'Adda FS - Vaprio D'adda - Inzago - Trezzo sull'Adda";
            case "Z310": return "Gessate M2 - Masate - Basiano - Trezzano Rosa - Grezzago - Trezzo sull'Adda";
            case "Z311": return "Gessate M2 - Pozzo d'adda - Vaprio d'Adda";
            case "Z312": return "Gessate M2 - Cambiago - Cavenago Brianza, Cavenago Di Brianza - Ornago - Burago Molgora - Vimercate";
            case "Z313": return "Gessate M2 - Masate - Basiano - Roncello - Busnago - Cornate D'adda - Ballusco - colnago - Verderio - Paderno D'Adda FS";
            case "Z314": return "Gessate M2 - Cambiago - Cavenago Brianza, Cavenago di brianza - Agrate Brianza - Caponago - Concorezzo - Monza FS";
            case "Z315": return "Gorgonzola M2 - Pessano con bornago - Caponago - Agrate brianza - Vimercate";
            case "Z317": return "Vimercate - Arcore FS - Lesmo - Camparada - Correzzana";
            case "Z318": return "Vimercate - Usmate-Velate - Carnate - Usmate";
            case "Z319": return "Arcore FS - Vimercate - Aicurzio - Bernareggio - Ronco Briantino - Carnate FS";
            case "Z321": return "Monza FS - Concorezzo - Vimercate - Bellusco - Mezzago - Busnago - Trezzano D'adda - Porto d’Adda";
            case "Z322": return "Cologno Nord M2 - Vimercate - Bellusco - busnago - Trezzano d'adda - Porto d'Adda";
            case "Z323": return "Cologno Nord M2 - Brugherio - Cologno Monzese - Monza - Concorezzo - Vimercate";

            case "Z501": return "Milano Famagosta - Assago - Rozzano - cassino scanasio - moirago -Zibido S.Giacomo, zibido san giacomo - Lacchiarella - Binasco";
            case "Z509": return "Motta Visconti - Noviglio - santa corinna - Binasco - Vernate - Casorate primo - Milano Famagosta";
            case "Z510": return "Milano Famagosta - Assago - Rozzano - cassino scanasio - moirago - Zibido s.giacomo, Zibido San Giacomo - casirate olona - Lacchiarella - Giussago";
            case "Z515": return "Milano Famagosta - Assago - Rozzano - Cassino Scanasio - moirago - Zibido S.giacomo, Zibido San giacomo";
            case "Z516": return "Milano Famagosta - Noviglio Santa Corinna - Rosate - Calvignasco - bubbiano - casate primo - motta visconti - Besate";

            case "Z551": return "Abbiategrasso - Cisliano - Bestazzo - Cusago - Assiano - Milano Bisceglie M1";
            case "Z552": return "Abbiategrasso - Albairate - Cerello - Corbella - S.Stefano Ticino, santo stefano ticino";
            case "Z553": return "Abbiategrasso - Vermezzo - Zelo Surrigone - Gudo Visconti - Rosate - Vigano - Gaggiano - Trezzano sul naviglio - Corsico - Milano Romolo M2";
            case "Z554": return "Albairate - Vermezzo FS - Zelo Surrigone - Gudo Visconti - rosate - Calvignasco - Bubbiano";
            case "Z555": return "Abbiategrasso - Vermezzo - Gudo Visconti - Mairano - Binasco - Rosate";
            case "Z556": return "Abbiategrasso FS - Soria Vecchia - Vecchia Soria - Ozzero - Caselle - Morimondo - Coronate - Fallevecchia - Besate - Motta Visconti";
            case "Z557": return "Gaggiano (De Gasperi) - Gaggiano FS - San Vito";
            case "Z559": return "Abbiategrasso FS - Cassinetta di lugagnano - Robecco - Magenta FS";
            case "Z560": return "Abbiategrasso FS - Vermezzo - Gaggiano - Trezzano sul Naviglio - Cesano Boscone - Corsico - Milano Bisceglie M1";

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
            case "Z166": return "Seregno FS - Lentate S.Seveso (Copreno)";
            default:
                return context.getString(R.string.directionsNotAvailableFor) + linea;
        }
    }
}
