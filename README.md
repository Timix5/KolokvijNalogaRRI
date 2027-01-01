# Processing – Morph in Image Mask

## Utemeljitev izbire

**Morph** omogoča postopno spreminjanje oblike elementa, pri čemer sprememba poteka z animiranim prehodom in ne z nenadno zamenjavo oblike.  
Ta tehnika se mi je zdela zanimiva predvsem za interaktivne grafične elemente, kot so kakšni gumbi in ikone, saj je tako lahko igra vizualno privlečnejša in bolj dinamična.  

**Image Mask** omogoča omejevanje vidnosti slike glede na masko. S tem lahko določimo, kateri deli slike so vidni in kateri so skriti.  
Ta primer sem si izbral, ker se mi je zdelo zanimivo implementirati nivo, katerega igralec mora razkriti sam.

## Možni scenariji uporabe

**Morph:**
1. Ko lik skoči ali pristane na tleh, se njegova oblika gladko splošči (squash) in raztegne (stretch), ne da bi ta potreboval kosti.
2. Namesto risanja več sličic se obraz lika ob pogovoru tekoče preoblikuje med zaprtimi usti, nasmehom, odprtimi usti, ...
3. Ko igralec skoči na gumijasto podlago, se ta v sredini vdolbe in se ob odskoku elastično vrne v prvotno obliko.
4. Balon ali mehurček se med polnjenjem postopoma napihuje, tik pred pokom pa se neenakomerno raztegne.
5. Trava se pod igralcem nagne v stran in zaniha nazaj. Tako ne potrebujemo kompleksne fizike.
6. Ko lik pobere poseben predmet, se njegova silhueta spremeni iz običajne v močnejšo obliko.
7. Predmet v igri, ki ga je mogoče pobrati, ves čas rahlo utripa s spreminjanjem oblike.
8. Ikona za pavzo se ob kliku gladko preoblikuje v trikotnik za nadaljevanje igre, gumbi pa se ob prehodu preoblikujejo.

**Image Mask:**
1. Maska v obliki stožca, ki sledi smeri igralčevega pogleda ali miške in v temni sobi razkriva le tisto, kamor posveti.
2. Ko igralec koplje skozi zemljo, se oblika maske sproti širi in odkriva spodnje plasti mape.
3. Premikajoč se krog na zaslonu za raziskovalno steklo razkrije skrito plast slike, na primer skrivna vrata v steni.
4. Maska v obliki ključavnice vrat ali daljnogleda, ki omeji pogled na majhen izsek zaslona, kar ustvari občutek opazovanja skozi ta predmet.
5. Krog ali zvezda, ki se ob koncu stopnje skrči okoli igralca v črnino in se na začetku naslednje stopnje spet razširi.
6. V igrah, kjer moraš očistiti umazano okno ali pobarvati platno, maska postopoma odkriva spodnjo, čisto ali barvno različico objekta.
7. Celotna mapa je prekrita s temo ali gosto meglo, okoli igralca pa je krog oziroma maska, ki se premika skupaj z njim in mu sproti odkriva le neposredno okolico ali pa se odkriti deli prikažejo za stalno.

## Navodila za uporabo

**Morph:** v igri je več zaslonov, ki vsebujejo gumbe. Ob prehodu miške se njihova obroba spremeni v različne oblike, na primer krog na tipkah za nadaljevanje in puščica na tipkah, ki te vrnejo nazaj na začetek igre.  

![Demonstracija Morph](screenshots/morphDemo.gif)

**Image Mask:** nivo igre vsebuje zemljevid, ki je prvotno prekrit z masko. Igralec nadzoruje ladjo, okoli katere je krožno območje, ki odstranjuje masko in tako počasi razkriva nivo.  

![Demonstracija Image Mask](screenshots/imageMaskDemo.gif)

## Kratka obrazložitev kode

**Morph:** ob ustvarjanju maske se najprej ustvari Pixmap velikosti zemljevida. Celoten Pixmap se zapolni s svetlo sivo barvo, zato je na začetku prekrit celoten zemljevid. Iz njega se nato ustvari tekstura, ki se uporablja za prikaz maske, pri čemer se nastavi linearno filtriranje za bolj gladek prikaz.

Metoda update() prejme trenutni položaj ladje in preveri, ali se je ta premaknila dovolj daleč od zadnje posodobitve. Če se ni, se posodabljanje preskoči. Sicer se položaj ladje pretvori v koordinate slike, pri čemer se koordinate omejijo na območje zemljevida. Na mestu ladje se nato s prozorno barvo izriše krog z določenim polmerom, s čimer se odstrani maska in razkrije zemljevid pod njo. Spremenjeni Pixmap se prenese v teksturo, ki jo metoda render() izriše čez celoten zemljevid.  

**Image Mask:** Ob koncu igre se prikažeta gumba Retry oziroma Next Level in Menu, ki uporabljata učinek Morph. Vsak gumb je sestavljen iz 40 oglišč, katerih položaji določajo njegovo obliko. Ob premiku miške nad gumb se njegova oblika začne postopoma spreminjati. Gumb Retry oziroma Next Level se iz zaobljenega pravokotnika spremeni v krog, gumb Menu pa v trikotnik.

Sprememba se izvede z interpolacijo med začetnimi in končnimi položaji oglišč, pri čemer se za gladek prehod uporablja eksponentna interpolacija. Ko uporabnik miško umakne z gumba, se ta postopoma vrne v prvotno obliko.
