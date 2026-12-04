# SpotifakeNg

This project was generated using [Angular CLI](https://github.com/angular/angular-cli) version 22.3.0.

## Development server

To start a local development server, run:

```bash
ng serve
```

Once the server is running, open your browser and navigate to `http://localhost:4200/`. The application will automatically reload whenever you modify any of the source files.

## Pubblicazione

Gli utenti con ruolo ARTIST possono pubblicare un album dalla barra superiore. Sono obbligatori una copertina, almeno un brano MP3 e, per ogni brano, un'immagine e un genere. Le immagini accettate sono PNG, JPEG e GIF; il limite è 100 MB per file e 500 MB per richiesta. I file sono salvati dal backend in `uploads/songs` e `uploads/images`, relativi alla sua directory di avvio. Il proxy Angular inoltra `/uploaded-images` al backend.

Il player riproduce gli MP3 caricati sul backend. I brani di esempio nello script SQL usano URL segnaposto e non includono file audio: per ascoltarli servono file effettivi autorizzati.

## Code scaffolding

Angular CLI includes powerful code scaffolding tools. To generate a new component, run:

```bash
ng generate component component-name
```

For a complete list of available schematics (such as `components`, `directives`, or `pipes`), run:

```bash
ng generate --help
```

## Building

To build the project run:

```bash
ng build
```

This will compile your project and store the build artifacts in the `dist/` directory. By default, the production build optimizes your application for performance and speed.

## Running unit tests

To execute unit tests with the [Vitest](https://vitest.dev/) test runner, use the following command:

```bash
ng test
```

## Running end-to-end tests

For end-to-end (e2e) testing, run:

```bash
ng e2e
```

Angular CLI does not come with an end-to-end testing framework by default. You can choose one that suits your needs.

## Additional Resources

For more information on using the Angular CLI, including detailed command references, visit the [Angular CLI Overview and Command Reference](https://angular.dev/tools/cli) page.


## Musica inclusa e licenze

I brani del database di esempio sono rilasciati con licenza **Creative Commons Attribution 3.0** ([CC BY 3.0](https://creativecommons.org/licenses/by/3.0/)) e provengono dall'Internet Archive. I file MP3 sono in `spotifake_java/uploads/songs` (il database salva solo il nome file).

| Artista | Album | Fonte |
|---|---|---|
| Nicolas Falcon | aaahh! | https://archive.org/details/NicolasFalcon-NicolasFalconaaahh011 |
| BLUnderwood | Geo Sync Deluxe | https://archive.org/details/BLUnderwood_Geo_Sync_Deluxe |
| Softspace | Room With A View | https://archive.org/details/mt012 |
| Digi Hartatak | Elevator Music | https://archive.org/details/elevatormusic |
| Growsound | Wet Highway | https://archive.org/details/badpanda006 |

Per usare il nuovo seed: ricreare il database con `spotifake_sql.sql` e riavviare il backend dalla cartella `spotifake_java`.

Brani aggiunti per i generi (licenze Creative Commons CC BY / CC BY-SA, 3.0 o 4.0, come indicato dagli autori sulla pagina di origine su Internet Archive):
- Pop: Meaning Isn't Based On The Importance Of Being, But On The Relationships In Betw - Hussalonia - https://archive.org/details/The_Public_Domain_EP
- Pop: ecstasy - ecstasy - https://archive.org/details/ecstasy_201504
- Pop: Boku mo... (Tiny Beat CM Version) - Orchestral Movement of 1932 - https://archive.org/details/BokuMo
- Rock: 80s extasis - David Fau Casquel - https://archive.org/details/JimenezylosSantos
- Rock: trilogia instrumental - David Fau Casquel y Javier Ribes - https://archive.org/details/TrilogiaChubbyMosh
- Rock: Intro - Dead in the Crawlspace - https://archive.org/details/DecomposeYourself
- Hip Hop: Go deeper - VA - https://archive.org/details/onmp163
- Hip Hop: rfl009-gosprom-01 - broadway - rfl009 - https://archive.org/details/rfl009
- Hip Hop: PerlssDj - 01 Tao - PerlssDj - https://archive.org/details/PerlssDj_-_Principio_de_Transferencia
- R&B: Love Overdose - Jyant - https://archive.org/details/JyantLoveOverdoseFrostClickFrostWireCreativeCommons
- R&B: Sex is the way - Buzzy Boys - https://archive.org/details/onmp167
- R&B: JONAY - Whatcha Wanna Do - Jonay - https://archive.org/details/Jonay_The_Darker_The_Sky_Is_The_Brighter_The_Stars_Shine
- Jazz: Concrete - Zero V - https://archive.org/details/onmp071
- Jazz: fame chasers and star f8ckers - smiling cynic - https://archive.org/details/FameChasersAndStarF8ckers
- Jazz: piano 45 - smilingcynic - https://archive.org/details/Piano45
- Classical: onclassical luisi mozart fantasie 4 c-minor 475 (akg c-414) - Gianluca Luisi - https://archive.org/details/onclassical-OC7Cs-twin
- Classical: Fantasía - Orquesta Arrecife - https://archive.org/details/packrat
- Classical: onclassical don-kosaken-chor anonymous abschied - Don Kosaken Chor - https://archive.org/details/onclassical-OC19S
- Indie: it only feels like something - ItOnlyFeelsLikeSomething - https://archive.org/details/ItOnlyFeelsLikeSomething
- Indie: stuck V 2.0 - Stuck - https://archive.org/details/Stuck_201410
- Alternative: BetaWaves4Blemongio - Concordant Opposition Productions - https://archive.org/details/ConcordantOpposition
- Alternative: a better way - Bert Jerred - https://archive.org/details/SongsByBertJerred
- Alternative: wish V2 - and other things - https://archive.org/details/WishV2
- Metal: Chubby pills for chubby rave - David Fau Casquel - https://archive.org/details/chubbymoshhomonimo
- Metal: 001BarnEMiller - Warfare - https://archive.org/details/WarfareVideoSoundtrack
- Metal: Ich bin alles - Die Leere im Kern deiner Hoffnung - https://archive.org/details/Wuerfel22-DLIKDH-Das_Leben_Ist_Komplex
- Reggaeton: Releeh - EOTO - https://archive.org/details/Eoto2010-09-17BellvueCo.Mishwaka
- Reggaeton: Waheeni - WoodbellyLIVEInO.K.C. - https://archive.org/details/WoodbellyLIVEInO.K.C.
- Reggaeton: Bang It - Monofónicos - https://archive.org/details/MNS006_VA--Colores_Paralelos
- Soul: Don't Know What To Do What To Say - Joel Bryan Juliano - https://archive.org/details/Roasted
- Soul: little swing - roberto daglio - https://archive.org/details/LittleSwing
- Soul: why - Maktubikan - https://archive.org/details/alg033
- Funk: Yakoezi - Humdrm - https://archive.org/details/onmp115
- Funk: Love & Mind - This Girl (Disco Romancin' Remix) - Disco Romancin' - https://archive.org/details/TDC043
- Blues: Naughty Waltz - mt021 - https://archive.org/details/mt021
- Blues: 1234 - Larry Heyl - https://archive.org/details/songpods
- Blues: Baby Please Don't Go - MF Foster/Big Joe Williams - https://archive.org/details/BabyPleaseDontGo_119
- Podcast: Anuncio-Regreso - SergioT. - https://archive.org/details/ElBatallonPluto
- Podcast: Promo Final Hoth Factory - Hoth Factory - https://archive.org/details/HothFactoryPodcast
- Podcast: Alerta DdJ 01. Agenda de retransmisiones Festival de Córdoba 2014 - Dias de Juego - https://archive.org/details/DiasDeJuego
- Funk: do robots have a god - smiling cynic - https://archive.org/details/DoRobotsHaveAGod

