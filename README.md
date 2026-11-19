# Hilleri

Hilleri lisää Minecraftin Java-versioon pienen, kymmenjalkaisen eläimen. Malli ja alkuperäinen 32 × 32 -tekstuuri ovat KoalaNallen tekemiä. Asenna modi sekä peliohjelmaan että palvelimelle. Erillistä animaatiokirjastoa ei tarvita.

## Asennus ja käynnistys

**Uusin julkaisu on Hilleri 1.1.0 Minecraft Java 26.3:lle.** Käytä Java 25:tä ja NeoForge-versiota 26.3.0.113 tai uudempaa 26.3-sarjan versiota. Lataa [Hilleri 1.1.0](https://github.com/KoalaNalle/Minecraft-Hilleri/releases/tag/v1.1.0) ja kopioi JAR Minecraft-asennuksesi `mods`-kansioon.

Tämän `main`-haaran lähdekoodi on Minecraft 26.2:lle (NeoForge 26.2.0.79). Minecraft 26.3:n lähdekoodi on [26.3-haarassa](https://github.com/KoalaNalle/Minecraft-Hilleri/tree/codex/minecraft-26.3). Alla olevat komennot toimivat kummassakin haarassa.

Jos kehität modia Windowsissa, aja komennot projektin kansiossa. Gradle etsii asennetun JDK:n automaattisesti. Linuxissa ja macOS:ssä käytä komentoa `./gradlew` ja aseta `JAVA_HOME` osoittamaan JDK 25:een.

```powershell
.\gradlew.bat runClient
.\gradlew.bat build
.\gradlew.bat runGameTestServer
.\gradlew.bat runClient -PclientSmokeTest
```

`runClient` avaa kehitysversion, `build` kääntää ja testaa modin sekä luo tiedoston `build/libs/hilleri-1.0.0.jar`, ja `runGameTestServer` ajaa palvelintestit erikseen. Valinnainen `-PclientSmokeTest` piirtää kuusi animaatiotilaa ja tallentaa kuvakaappauksen kansioon `run/screenshots/`. Ensimmäinen ajo lataa tarvittavat riippuvuudet.

Kutsumiseen voi käyttää komentoa `/summon hilleri:hilleri`. Luovassa tilassa **Hillerin luomismuna** löytyy luomismunien välilehdeltä.

## Mistä hillerin löytää?

Hillereitä syntyy Ylämaailmassa 1–2 yksilön ryhmissä. Niiden syntymispaino on 6 suhteessa alueen muihin eläimiin.

- Niitty, kirsikkalehto, tuuliset kukkulat ja tuulinen metsä
- Metsä, kukkametsä, koivumetsä ja vanha koivumetsä
- Tasanko, auringonkukkatasanko ja taiga

Hilleri tarvitsee eläimille sopivan alustan ja yli 8:n valoisuuden. Minecraftin tavalliset eläinten syntymisrajat ovat voimassa, joten uusia alueita tutkimalla on helpointa arvioida, kuinka usein hillereitä löytyy.

## Ruokinta ja käyttäytyminen

- Hillerillä on **6 sydäntä**. Se kuljeskelee, pysähtelee, ui ja väistää vaaroja. Perusliikkumisnopeus on **0,46**. Vanhoihin tallennuksiin jäänyt oletusnopeus 0,23 päivittyy ladattaessa, ja erikseen asetettu nopeus säilyy.
- Villi hilleri välttelee susia, kettuja, vihamielisiä olentoja ja lähelle tulevaa pelaajaa. Kyykisty tai pidä kukkaa kädessä, kun lähestyt sitä.
- **Yksi kukka kesyttää** hillerin. Uusi kukka parantaa yhden sydämen verran ja saa lisääntymiskykyisen aikuisen rakkaustilaan. Kun ruokit kaksi lähekkäin olevaa aikuista, ne voivat saada poikasen. Poikanen perii toisen vanhemman omistajan.
- Kesy hilleri seuraa omistajaansa. Tyhjällä kädellä voit käskeä sen odottamaan tai jatkamaan seuraamista. Vaaran uhatessa se yrittää suojautua omistajan taakse tai pakenee, jos reittiä suojaan ei ole.
- Nälkäinen hilleri etsii lähistöltä maassa kasvavan kukan ja syö sen itse. Uusi hilleri tulee nälkäiseksi 1–2 minuutissa. Aterian jälkeen se etsii ruokaa uudelleen 5–6 minuutin kuluttua. Pelisääntö `minecraft:mob_griefing` rajoittaa maassa kasvavien kukkien syömistä. Kädestä ruokkiminen toimii myös silloin, kun sääntö on pois päältä.
- Jokaisesta syödystä kukasta syntyy **yksi väriaine** 120 pelitikin kuluttua (noin kuusi sekuntia). Ajastin jatkuu, kun hilleri on ladattuna. Väri määräytyy kukan mukaan, ja odottavat ateriat säilyvät tallennuksessa. Kaikki `minecraft:flowers`-tunnisteen kukat kelpaavat. Tunnistamaton modikukka tuottaa vaaleanpunaista väriainetta, ellei datapaketti määritä sille väriä. Värimääritykset ovat kansiossa `data/hilleri/tags/item/flower_dyes/`. Hilleri voi sulattaa kerralla enintään 32 ateriaa.

## Malli ja testaus

Alkuperäiset tiedostot ovat kansiossa `assets-original/`. Kymmenen jalan nivelet liikkuvat kävellessä aaltomaisesti, ja korvat kääntyvät katseen mukana. Hillerillä on omat liikkeet lepäämiseen, syömiseen, pelästymiseen ja uimiseen. Poikaset ovat aikuisia pienempiä. Äänet ja luomismunan kuvake käyttävät pelin omia resursseja.

Projektin `build` ajaa palvelintestit automaattisesti. Niissä tarkistetaan muun muassa kukan syöminen ilman pelaajaa, väriaineen syntyminen, kesyttäminen, lisääntyminen, uiminen ja syntymisalueet. [Testiraportti](docs/verification.md) · [Mallin esikatselu](docs/hilleri-preview.png)

Kaikki oikeudet pidätetään.
