# Testaus

Hilleri 1.1.0 testattiin Windowsissa 19.11.2026 Minecraft Java 26.3:lla, NeoForge-versiolla 26.3.0.113, Gradle-versiolla 9.2.1 ja Java 25:llä.

## Koonti ja palvelin

Komento `.\gradlew.bat build --console=plain` käänsi ja paketoi modin, tarkisti resurssit ja käynnisti NeoForgen GameTest-palvelimen. Kaikki **11 testiä läpäistiin**. Näistä kymmenen testaa Hilleriä ja yksi kuuluu Minecraftiin.

| Testi | Tarkistettu toiminta |
| --- | --- |
| `feeding` | Yksi kukka kesyttää hillerin. Jokainen ruokinta kuluttaa yhden kukan, ja väriainetta syntyy 120 pelitikin kuluttua. |
| `saved_digestion` | Omistaja, nälkä, väriaine ja jäljellä oleva aika säilyvät tallennuksessa. |
| `breeding` | Kaksi ruokittua kesyä aikuista saa poikasen ja poikanen perii omistajan. |
| `foraging` | Nälkäinen villi hilleri kävelee voikukan luo, syö sen ilman pelaajan apua ja tuottaa keltaista väriainetta. |
| `griefing_disabled` | Maassa kasvava kukka säilyy, kun `minecraft:mob_griefing` on pois päältä. |
| `biomes_and_registration` | Uusi 26.3:n syntymisasetus sisältää hillerin vain 11 sallitulla alueella. Paino on 6 ja ryhmäkoko 1–2. Myös luomismuna ja Netherin rajaus tarkistettiin. |
| `flower_colors` | Kaikki Minecraftin kukkatunnisteeseen kuuluvat esineet kelpaavat. Niille löytyy kelvollinen väriaine. |
| `shelter` | Kesy hilleri siirtyy omistajan taakse zombin lähestyessä. |
| `swimming` | Hilleri nousee pintaan tai poistuu vedestä ja säilyttää täydet elinvoimapisteet. Reitinhaku välttelee tulta ja laavaa. |
| `movement_speed` | Uuden hillerin nopeus on 0,46. Vanha oletusnopeus päivittyy ja erikseen asetettu nopeus säilyy. |

## Peliohjelma

Komento `.\gradlew.bat runClient -PclientSmokeTest --console=plain` käynnisti Minecraft 26.3:n ja piirsi kuusi hillerin tilaa. Testi tarkisti aikuisen ja poikasen mallit, kymmenen jalan nivelet, korvat, animaatioiden asentojen nollauksen ja alkuperäisen tekstuurin. Alla oleva kuvakaappaus on tästä ajosta.

![Hillerin kuusi animaatiotilaa Minecraft 26.3:ssa](hilleri-preview.png)

Tarkistimme myös, että jaettava JAR sisältää modin ja sen riippuvuustiedot, alkuperäisen tekstuurin ja syntymisasetukset. Pelin normaalissa selviytymistilassa havaittava syntymistiheys sekä moninpeli jäivät automaattisten testien ulkopuolelle.
