# Processing – Morph in Image Mask

## Utemeljitev izbire

**Morph** omogoča postopno spreminjanje oblike elementa, pri čemer sprememba poteka z animiranim prehodom in ne z nenadno zamenjavo oblike.  
Ta tehnika se mi je zdela zanimiva predvsem za interaktivne grafične elemente, kot so kakšni gumbi in ikone, saj je tako lahko igra vizualno privlečnejša in bolj dinamična.  

Možni scenariji uporabe:
1. Gumbi, ki ob prehodu miške spremenijo obliko.
2. Prehodi med ikonami v navigacijskem meniju.
3. Animacije logotipov in grafičnih simbolov.
4. Interaktivni elementi v računalniških igrah.
5. Preoblikovanje grafičnih elementov v predstavitvah.
6. Animirani prehodi med različnimi stanji uporabniškega vmesnika.
7. Vizualizacija spreminjanja geometrijskih oblik.
8. Dinamični indikatorji napredka.

**Image Mask** omogoča omejevanje vidnosti slike glede na masko. S tem lahko določimo, kateri deli slike so vidni in kateri so skriti.  
Ta primer sem si izbral, ker se mi je zdelo zanimivo implementirati nivo, katerega igralec mora razkriti sam.  

Možni scenariji uporabe:
1. Fog of War oziroma megla vojne v računalniških igrah.
2. Krožno razkrivanje zemljevida okoli igralca.
3. Prehodi med slikami z uporabo animiranih mask.
4. Učinki razkrivanja fotografij.
5. Prikazovanje delov slike skozi geometrijske oblike.
6. Poudarjanje določenega območja fotografije.
7. Interaktivne predstavitve geografskih zemljevidov.
8. Vizualni učinki pri animaciji uporabniških vmesnikov.

## Navodila za uporabo

**Morph:** v igri je več zaslonov, ki vsebujejo gumbe. Ob prehodu miške se njihova obroba spremeni v različne oblike, na primer krog na tipkah za nadaljevanje in puščica na tipkah, ki te vrnejo nazaj na začetek igre.  

![Demonstracija Morph](screenshots/morph.gif)

**Image Mask:** nivo igre vsebuje zemljevid, ki je prvotno prekrit z masko. Igralec nadzoruje ladjo, okoli katere je krožno območje, ki odstranjuje masko in tako počasi razkriva nivo.  

![Demonstracija Image Mask](screenshots/imageMaskDemo.gif)
