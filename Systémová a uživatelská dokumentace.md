# Enterprise Messages

**Kompletní uživatelská příručka, příručka správce serveru a technická dokumentace**

> Příručka spojuje pokyny pro používání mobilní aplikace s nasazením a správou serveru, vývojovými postupy a technickým
> popisem. Část o mobilní aplikaci odpovídá verzi 1.0; správcovská a technická část vychází z dokumentace serveru.

## Jak příručku používat

Oddíl o mobilní aplikaci je určen jejím uživatelům. Správa serveru je určena správci IT, vývojářská část vývojářům a
technická část popisuje rozhraní a databázové řešení. Postupy vývoje a testování používejte pouze v odděleném
neprodukčním prostředí. Číslování částí v dokumentaci serveru je zachováno podle původního zdroje.

## Obsah

- [Mobilní aplikace](#mobilni-aplikace): účet a přihlášení, pracovní prostory, kanály a zprávy, nastavení, šifrovací
  klíče, oznámení, řešení problémů a bezpečnost.
- [Správa serveru](#sprava-serveru): příprava, konfigurace, spuštění, distribuce APK, dokumentace, údržba, certifikáty,
  zálohování, aktualizace a řešení problémů.
- [Vývojářská příručka](#vyvojarska-prirucka): hot reload, vývojová data, testy, JavaDoc a export klientské konfigurace.
- [Technická dokumentace](#technicka-dokumentace): databázové migrace, komunikační rozhraní, trvalé fronty a limity
  provozu.

---
<a id="mobilni-aplikace"></a>

## Enterprise Messenger — uživatelská příručka

Platí pro verzi aplikace 1.0 (`Enterprise messenger`).

Příručka popisuje, jak se aplikací pracovat: přihlášení, virtuální servery, kanály, psaní zpráv,
nastavení profilu a zálohování šifrovacích klíčů. Popis odpovídá skutečnému chování aplikace
(včetně míst, kde zatím chybí funkce – viz [Omezení a známé nedostatky](#14-omezení-a-známé-nedostatky)).

---

### Obsah

1. [Co aplikace umí](#1-co-aplikace-umí)
2. [Než začnete](#2-než-začnete)
3. [Ovládání aplikace](#3-ovládání-aplikace)
4. [Registrace a přihlášení](#4-registrace-a-přihlášení)
5. [Virtuální servery](#5-virtuální-servery)
6. [Kanály a přímé konverzace](#6-kanály-a-přímé-konverzace)
7. [Zprávy](#7-zprávy)
8. [Nastavení a profil](#8-nastavení-a-profil)
9. [Záloha a obnova šifrovacích klíčů](#9-záloha-a-obnova-šifrovacích-klíčů)
10. [Odhlášení a reset identity zařízení](#10-odhlášení-a-reset-identity-zařízení)
11. [Oznámení](#11-oznámení)
12. [Stav připojení a co znamená](#12-stav-připojení-a-co-znamená)
13. [Řešení problémů](#13-řešení-problémů)
14. [Omezení a známé nedostatky](#14-omezení-a-známé-nedostatky)
15. [Bezpečnost](#15-bezpečnost)

---

### 1. Co aplikace umí

Enterprise Messenger je šifrovaná chatovací aplikace pro firemní (on‑premise) server. Umožňuje:

- vytvořit účet a přihlásit se k firemnímu serveru,
- přepínat mezi **virtuálními servery** (pracovní prostory) a jejich **kanály**,
- **psát si 1:1 s kolegou** přes dlaždici *Direct Messages*,
- psát a číst si end‑to‑end šifrované zprávy v reálném čase,
- spravovat (pro správce) členy serveru a kanálu, přejmenovávat a mazat servery a kanály,
- zálohovat a obnovovat šifrovací klíče chatu,
- dostávat oznámení o nových zprávách.

Zprávy se do serveru posílají už zašifrované – server umí uložit pouze nečitelný text.

---

### 2. Než začnete

| Co potřebujete      | Detail                                                                                                                                                                                                                     |
|---------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Telefon nebo tablet | Android 11 a novější (od Androidu 13 jsou klíče chráněné nejlépe)                                                                                                                                                          |
| Aplikaci            | **Nainstaluje vám ji správce** – nic si nemusíte stahovat ani nastavovat                                                                                                                                                   |
| Síť                 | Stačí připojení k internetu. Pokud je server přímo u vás v kanceláři, musí být telefon ve **stejné WiFi nebo síti** – záleží na nastavení, které volí správce                                                              |
| Přístup             | **Účet si vytvoříte sami přímo v aplikaci** (jméno a heslo). Aby se vám ale něco zobrazilo, **musí vás správce serveru přidat do svého serveru a do kanálu** – vždy podle vašeho čísla účtu (viz Nastavení › **Your ID**). |
| Oprávnění           | Aplikace se zeptá na **oznámení**. **Přístup k místní síti** se ptá jen na nejnovějším Androidu (17 a výš) a jen tehdy, pokud server vypadá jako stroj ve vaší síti (adresa typu `192.168.x.x` nebo místní název)          |

Důležité:

- **Aplikace je spojená jen s vaším firemním serverem** a tento cíl se v aplikaci nedá měnit.
  Není to chyba – je to záměr, který vás chrání: nikdo vás nemůže přimět k přihlášení
  k cizímu serveru. Když se server ve firmě změní, novou aplikaci vám nainstaluje správce.
- **Skutečný server × pracovní prostor:** skutečný server je ten jeden firemní. To, co v aplikaci
  vytváříte a přepínáte, jsou **virtuální servery** (pracovní prostory) – tedy jen skupiny dat
  na tom jednom serveru. Proto dialog *Add virtual server* ptá pouze na název.
- **Spojení se serverem je vždy šifrované.** Nesifrované spojení aplikace odmítne.
- **Běžné zálohování Androidu klíče nepřenáší** – po výměně telefonu nebo přeinstalování
  nepomůže. K tomu slouží vlastní záloha klíčů v Nastavení.

---

### 3. Ovládání aplikace

Hlavní obrazovky aplikace: **Přihlášení**, **Registrace**, **Servery**, **Kanály**, **Zprávy**
a **Nastavení**.

#### Telefon

- Dole je spodní lišta s jedinou položkou **Servers** (seznam virtuálních serverů).
- **Nastavení otevřete přes trojtečku (přetečné menu) v horní liště** → *Settings*.
- Vytahovací menu (drawer) se na telefonu nezobrazuje.
- Na přihlašovací a registrační obrazovce nejsou spodní lišta ani horní lišta vidět.

#### Tablet nebo velký displej

- Místo spodní lišty je **vytahovací menu** s položkami **Servers** a **Settings**.
  Otevírá se gestem od levého okraje nebo klepnutím na ikonu menu.
- Na velmi velkém displeji (například tablet na šířku) je menu trvale rozbalené na levé straně.
- Servery se řadí do mřížky – počet sloupců se přizpůsobí šířce obrazovky.

#### Hlavička menu

V hlavičce vytahovacího menu je název *Enterprise Messenger* a pod ním jméno přihlášeného
uživatele (nebo *„Not logged in“*).

#### Obecná pravidla

- **Klepnutí** = otevřít / přepnout.
- **Podržení prstu** = nabídka akcí (přejmenovat, smazat, přidat člena…).
- Návrat o úroveň zpět = systémové tlačítko Zpět nebo šipka zpět v horní liště.
- Tmavý i světlý režim se přebírá **ze systému** – přepínač v aplikaci není.

---

### 4. Registrace a přihlášení

Po spuštění se aplikace přihlásí sama, pokud má uložené sezení. Jinak zobrazí přihlášení.

#### Přihlášení (Log In)

1. Zadejte **Username** a **Password** (u hesla je ikona oka pro zobrazení).
2. Stiskněte **Log In**.
3. Po úspěchu se aplikace připojí k serveru a otevře seznam serverů.

Chybová hlášení se zobrazují červeně přímo ve formuláři:

| Hláška                                                                     | Význam / co dělat                                                                                                                          |
|----------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------|
| *Please fill in all fields*                                                | Vyplňte jméno i heslo.                                                                                                                     |
| *Login failed. Please check your credentials.*                             | Špatné jméno nebo heslo.                                                                                                                   |
| *This device belongs to the account %s…*                                   | Zařízení je už spárované s jiným účtem – viz [reset identity](#10-odhlášení-a-reset-identity-zařízení).                                    |
| *The server lives on this network, so the app needs Local network access…* | Chybí oprávnění přístupu k místní síti – povolte ho v *Nastavení systému › Aplikace › Enterprise messenger › Oprávnění › Poblíž zařízení*. |

Přihlašovací heslo se v telefonu **neukládá** – uchovává se jen ověřovací token.

#### Registrace nového účtu

1. Na přihlášení klepněte na **Don't have an account? Register**.
2. Vyplňte **Username**, **Password** a **Confirm Password**.
3. Stiskněte **Register**.

Podmínky, které se při registraci kontrolují:

- všechna pole musí být vyplněná,
- heslo a jeho opakování se musí shodovat (*Passwords do not match*),
- **heslo musí mít alespoň 6 znaků** a **jméno 3 až 50 znaků** – hlídá to server a hlášky
  jsou česky, např. *Heslo musí mít alespoň 6 znaků*, *Uživatelské jméno musí mít 3 až 50 znaků*,
- zařízení nesmí být spárované s jiným účtem,
- zařízení musí mít k dispozici svůj šifrovací klíč (jinak registrace neproběhne).

**Žádné další požadavky na složitost hesla nejsou** (nestačí tam číslo ani znak). Zvolte si
proto heslo sami dostatečně dlouhé a unikátní. Pokud je jméno už obsazené, server odpoví
*Username already exists*; jiná selhání hlásí *Registration failed. Username may be taken.*

#### Co bude následovat

Účet máte, ale **obsah se objeví až poté, co vás správce serveru přidá do svého serveru
a do kanálu.** Pošlete mu číslo svého účtu (Nastavení › **Your ID**). Do té doby uvidíte jen
dlaždici *Direct Messages*. Podrobnosti v kapitole [Co uvidíte hned po registraci](#co-uvidíte-hned-po-registraci).

---

### 5. Virtuální servery

Obrazovka **Servers** je domovská. Je to mřížka dlaždic; každá dlaždice má kulatou ikonu,
název a podtitulek s typem serveru (například *Workspace*). Dlaždice **Direct Messages**
je zvláštní – slouží k rozhovorům 1:1, viz [Přímé konverzace 1:1](#přímé-konverzace-11-direct-messages).

> **Upřesnění pojmů:** dlaždice zde nejsou samostatné servery, ke kterým byste se připojovali.
> Skutečný server je jediný – ten firemní, se kterým je aplikace spojená. Dlaždice jsou
> **virtuální servery** (pracovní prostory), které na něm existují. Proto se při přidání
> zadává jen název, nikdy ne nějaká adresa.

#### Kdo může co

| Činnost                                                                 | Kdo to může udělat                                             |
|-------------------------------------------------------------------------|----------------------------------------------------------------|
| **Vytvořit server**                                                     | **kdokoli** – kdo server vytvoří, je automaticky jeho správcem |
| Přejmenovat server, smazat server                                       | správce tohoto serveru                                         |
| Přidat uživatele, odebrat uživatele, zablokovat a odblokovat            | správce tohoto serveru                                         |
| Vytvořit kanál, přejmenovat kanál, smazat kanál, přidat člena do kanálu | správce tohoto serveru                                         |
| Otevírat kanály a psát v nich                                           | každý, koho správce do kanálu přidá                            |

- **Správcem jste automaticky ve všech serverech, které sami vytvoříte.**
- **Cizí server nevidíte, dokud vás do něj jeho správce nepřidá.** Seznam dlaždic obsahuje
  jen servery, do kterých patříte – žádné „procházení cizích“ neexistuje.
- **Stejné to platí o kanálech:** kanál, ve kterém nejste, se vám nikde neobjeví.
- **V aplikaci nikoho na správce nepovýšíte** – role se v nabídce serveru měnit nedá,
  správcem zůstává ten, kdo server vytvořil.

#### Co uvidíte hned po registraci

- Nový účet uvidí dlaždici **Direct Messages** – tu si aplikace připraví sama a psát v ní
  se dá hned ([Přímé konverzace 1:1](#přímé-konverzace-11-direct-messages)).
- **Firemní prostory se objeví až poté, co vás jejich správce přidá do svého serveru
  a do konkrétního kanálu.** Potřebuje k tomu číslo vašeho účtu – najdete ho v
  Nastavení › **Your ID** (dlouhým podržením ho zkopírujete a pošlete).
- **Prázdný seznam tedy není chyba** – ozvěte se správci serveru.
- Nebo si vlastní pracovní prostor vytvořte sami: stiskněte **plus** a stanete se
  jeho správcem.

#### Přidání serveru

1. Klepněte na **plus** (plovoucí tlačítko vpravo dole).
2. V dialogu **Add virtual server** zadejte **Server name** (max. 100 znaků).
3. Stiskněte **Add** (nebo **Cancel** pro zrušení).

Název je povinný – prázdný formulář vrátí *Please fill in all fields*.

#### Otevření serveru

Klepnutím na dlažlici se do serveru přepnete a otevře se seznam jeho kanálů.

#### Správa serveru (podržení dlaždice)

Podržením dlaždice se otevře nabídka. Její obsah závisí na vaší roli:

| Role            | Dostupné akce                                                          |
|-----------------|------------------------------------------------------------------------|
| Běžný člen      | jen **Switch** – a to je totéž jako dlaždici klepnout                  |
| Správce serveru | **Add member**, **Admin Panel**, **Rename**, **Delete** (a **Switch**) |

Správce serveru tedy může: **přidávat a odebírat uživatele**, **přejmenovat** a
**smazat server** a veškerou správu kanálů (viz [Kanály](#6-kanály-a-přímé-konverzace)).
Pozor: tlačítka **Ban User** a **Unban User** v nabídce sice jsou, ale zablokovat uživatele
může jen **hlavní správce celého serveru** – běžný správce pracovního prostoru na to
nemá oprávnění a dostane hlášku.

- **Rename** – dialog *Rename virtual server*, stejné pole jako při vytvoření, tlačítko **Save**.
- **Delete** – potvrzovací dialog *Delete virtual server* s dotazem na název; pozor, smazání
  je nevratné.
- **Add member** – dialog *Add server member*, pole **User ID** (číselné). Nečíselný vstup
  vrátí *Enter a valid numeric user ID*, po úspěchu se objeví *Member added*.
- **Admin Panel** – seznam členů ve formátu `User ID: <id> (<role>)`. Klepnutím na člena
  otevřete jeho správu s akcemi **Remove from Server**, **Ban User**, **Unban User**.
  Potvrzení se hlásí jako *Member removed from server*, *User banned*, *User unbanned*.
  Prázdný seznam oznámí *No members found*.
- **Switch** – otevře tento server; stejný výsledek má obyčejné klepnutí na dlaždici.

**Kde zjistíte User ID:** Nastavení › řádek **Your ID:** (text je dlouhým podržením označitelný
a dá se zkopírovat a předat správci).

#### Oprávnění

Akce vyžadující roli správce vám jakožto běžnému členovi server nedovolí – aplikace
v takovém případě zobrazí dlouhé hlášení, např.
*You do not have permission to do that on this server*.

---

### 6. Kanály a přímé konverzace

Po otevření serveru se zobrazí seznam kanálů. Titulek obrazovky je název serveru.
Každý řádek je karta s kulatou značkou **#** a názvem kanálu.

- **Klepnutí** na kanál otevře zprávy.
- **Podržení** kanálu zobrazí nabídku – **pouze pro správce serveru**:
  *Add channel member*, *Remove channel member*, *Rename*, *Delete*.
- **Přidání kanálu**: plovoucí tlačítko **plus** (zobrazuje se jen správcům serveru) →
  dialog **Add channel** → vyplňte **Channel name** → **Add**.
- **Přidání člena kanálu**: podržení kanálu → *Add channel member* → dialog
  *Add member to channel* → zadejte **User ID**. Potvrzení: *Channel member added*.

Platí omezení: **kanál si nemůžete sami najít ani se do něj sami přihlásit.** Kanál se zobrazí
jen tehdy, když vás do něj správce serveru přidá (kanál vytvoří a zadá vaše číslo účtu).
Stejně tak neexistuje akce „opustit kanál“ – ozvěte se správci serveru.

#### Přímé konverzace 1:1 (Direct Messages)

Psát si přímo s kolegem můžete – slouží k tomu dlaždice **Direct Messages** na obrazovce
*Servers*. Vytvoří se sama, jakmile se poprvé přihlásíte.

1. Klepněte na dlaždici **Direct Messages**.
2. Uvidíte **seznam lidí**, se kterými si píšete – každý řádek nese jméno kolegy
   a nepřečtené konverzace jsou **tučně**.
3. Nový rozhovor začnete **plus** vpravo dole → dialog **Start Direct Message** →
   zadejte **číslo účtu** (User ID) kolegy → **Start**.
4. Klepnutím na řádek otevřete běžné zprávy, kde si píšete jako v kanálu.

Co můžete potkat:

| Hláška                            | Význam                                                                              |
|-----------------------------------|-------------------------------------------------------------------------------------|
| *Invalid User ID*                 | Zadáno nečíslo.                                                                     |
| *User does not exist*             | Takové číslo účtu neexistuje – ověřte ho v Nastavení dotyčného (řádek **Your ID**). |
| *Cannot start a DM with yourself* | Zadáli jste vlastní číslo.                                                          |
| *DM channel ready*                | Konverzace je připravena, řádek se objeví v seznamu.                                |

- Rozhovor je vedený jako běžný šifrovaný kanál, jen má dva účastníky.
- **Dalšího člověka do stejného rozhovoru z této obrazovky nepřidáte** – začněte nový.
- Prázdný seznam nemá žádnou vysvětlující hlášku; prostě zatím nikdo nepíše.

---

### 7. Zprávy

Obrazovka zpráv má titulek podle názvu kanálu, seznam zpráv a na dole zaoblené vstupní pole.

#### Odeslání zprávy

1. Klepněte do pole **Type a message…** (zpráva není nijak omezená do délky; pole jen roste
   na maximálně čtyři řádky a pak se uvnitř posouvá).
2. Pošlete ji **kulatým tlačítkem se šipkou** nebo klávesovou akcí **Send/Enter**.
3. Prázdný text se odeslat nedá.

#### Vzhled zpráv

| Typ                | Zobrazení                                               |
|--------------------|---------------------------------------------------------|
| Vaše zpráva        | bublina vpravo, text, čas (HH:mm) a **značka odeslání** |
| Zpráva ostatních   | bublina vlevo, **jméno odesílatele tučně**, text a čas  |
| Neznaný odesílatel | jméno *Server User*                                     |

Vlastní jméno se v seznamu zobrazuje jako **You**.

#### Značka u vaší zprávy

| Značka | Význam                            |
|--------|-----------------------------------|
| ◌      | zpráva zatím nedorazila na server |
| ✓      | odesláno                          |
| ✓✓     | doručeno příjemcům                |

#### Komu zpráva došla (podržení)

**Podržením vlastní zprávy** se otevře dialog **Message status** se třemi oddíly:

- **Read by** – kdo si zprávu přečetl,
- **Delivered to** – komu byla doručena,
- **Pending** – kdo ji ještě nemá.

Prázdný oddíl zobrazí *Nobody yet*, zavírá se tlačítkem **Close**. U zprávy, která se ještě
nedostala na server, se místo statistik objeví *This message has not reached the server yet*.
Cizí zprávy podržení nemají.

U zpráv **není** indikátor šifrování ani „kolega právě píše…“.

#### Historie

- Otevřením kanálu se zobrazí poslední zprávy a seznam skočí dolů.
- **Posouváním nahoru se postupně načítají starší zprávy.**
- Nové zprávy se stahují průběžně. Seznam doskočí dolů jen tehdy,
  když už jste u konce – ve čtení vás tedy nic neruší.
- Zprávy se **nedávají do fronty**: pokud je server nedostupný, zpráva se neodešle
  a zobrazí se *Server cannot be reached*. Po obnovení spojení ji pošlete znovu.

#### Odpojení

**Rámeček vstupního pole slouží jako ukazatel stavu připojení** – viz
[Stav připojení](#12-stav-připojení-a-co-znamená).

#### Odchod ze zprávy

Tlačítko „opustit kanál“ neexistuje; stačí vrátit se tlačítkem Zpět na seznam kanálů.
Zprávy z kanálu, na který se právě díváte, se jako oznámení nezobrazují.

---

### 8. Nastavení a profil

Nastavení otevřete: **telefon** – trojtečka v horní liště → *Settings*;
**tablet** – vytahovací menu → *Settings*.

#### Účet

První karta se jmenuje **Account**.

- **Logged in as: <jméno>** (nebo *Not logged in*).
- Profil z serveru: zobrazované jméno, **@prezývka**, **Your ID: <číslo>** a **Registered <datum>**.
  Prázdné řádky se skryjí.
- **Edit display name** – změní zobrazované jméno (dialog předvyplněný aktuální hodnotou,
  OK/Cancel). Po úspěchu *Display name updated*. Prázdné jméno server odmítne.
- **Log Out** – odhlásí a vrátí na přihlášení.

> Poznámka: nadpis první karty zobrazuje pomocný text *„This is settings fragment“* – jde
> o nedodělek zobrazení, ne o chybu na vaší straně.

#### Šifrovací klíče

Druhá karta se jmenuje **Encryption keys** s vysvětlením:

> Chat keys exist only on this device and cannot be restored by the server. Back them up to
> read your message history after you lose the phone or reinstall.

Akce v ní jsou popsány v následující kapitole.

---

### 9. Záloha a obnova šifrovacích klíčů

**Proč:** klíče k zašifrovaným zprávám existují **jen ve vašem telefonu**. Server je nemá
a nedokáže je obnovit. Když telefon ztratíte, rozbijete nebo aplikaci přeinstalujete,
bez zálohy **ke své historii zpráv už nikdy nebudete mít přístup**.

#### Vytvoření zálohy

1. Nastavení → **Encryption keys** → **Back up chat keys**.
2. Systémový dialog *Vytvořit dokument* zvolte, kam soubor uložit (název
   `enterprise-messenger-keys.txt`).
3. V dialogu **Choose a passphrase** zadejte dvakrát heslo zálohy – **minimálně 8 znaků**.
4. Hotovo potvrdí hláška *Backed up <N> channels*.

Možná hlášení:

| Hláška                                        | Význam                                                   |
|-----------------------------------------------|----------------------------------------------------------|
| *This device has no chat keys to back up yet* | Zatím nejste v žádném kanálu – záloha nemá co obsahovat. |
| *Use at least 8 characters*                   | Heslo je příliš krátké.                                  |
| *The passphrases do not match*                | Heslo a jeho opakování nesouhlasí.                       |

**Postupujte opatrně:** soubor i heslo uložte na bezpečná místa odděleně.
Záloha je vždy šifrovaná a **bez hesla ji neotevřete** – zapomenuté heslo znamená ztrátu zálohy.
Záloha se **nikam neposílá** – putuje pouze do souboru, který sami vyberete.

#### Obnova ze zálohy

1. Nastavení → **Encryption keys** → **Restore from backup**.
2. Vyberte soubor se zálohou.
3. V dialogu **Passphrase of the backup** zadejte heslo.
4. Po úspěchu: *Restored keys of <N> channels*.

| Hláška                               | Význam                            |
|--------------------------------------|-----------------------------------|
| *Wrong passphrase*                   | Heslo neodpovídá záloze.          |
| *That file is not a chat key backup* | Vybraný soubor není záloha klíčů. |

#### Co záloha obsahuje a neobsahuje

- **Obsahuje:** klíče kanálů (to stačí k přečtení historie zpráv).
- **Neobsahuje:** identifický klíč zařízení (zůstává v telefonu, nejde vyexportovat)
  ani odvozená tajemství s jednotlivými uživateli – ta se obnoví sama.

---

### 10. Odhlášení a reset identity zařízení

Jedno zařízení = jeden účet. Identifický šifrovací klíč zařízení je spárovaný s jedním účtem,
proto se pod jiným účtem nepřihlásíte, dokud identitu nevymažete.

#### Odhlášení (Log Out)

Nastavení → **Log Out**. Smaže se sezení a aplikace se vrátí na přihlášení.
**Klíče zůstávají zachované** – po přihlášení stejného účtu historii čtete dál.

#### Reset encryption identity

Nastavení → **Encryption keys** → **Device identity** → **Reset encryption identity** →
potvrďte dialog *Reset encryption identity?*.

- Potvrzovací dialog zobrazí jméno účtu, na který je zařízení vázané
  (nebo variantu textu pro zařízení bez účtu).
- Po provedení: *The device identity and its chat keys were deleted* a aplikace jde na přihlášení.
- Při neúspěchu: *The device identity could not be deleted; try again*.

> ⚠️ **Toto je nevratná operace.** Smaže se identita zařízení **i všechny klíče chatu**.
> Zprávy, ke kterým nemáte zálohu, budou **navždy nečitelné**. Proveďte ji jen tehdy,
> když chcete zařízení předat někomu jinému nebo přecházíte na jiný účet – a vždy
> **nejprve vytvořte zálohu klíčů**.

---

### 11. Oznámení

- Oznámení se zobrazí, když **přijde nová zpráva do kanálu, který právě nemáte otevřený**.
- **Klepnutí na oznámení vás rovnou otevře daný kanál** – nic nemusíte hledat.
- Oznámení ke kanálu se smaže, jakmile kanál otevřete.
- Titulek zatím ukazuje číslo kanálu (`Channel #<id>`) místo jeho názvu; text říká počet
  nových zpráv (*1 new message* / *N new messages*).
- **Zprávy dojdou i při zavřené aplikaci.** Na pozadí běží služba, která drží spojení
  se serverem, a proto je **po celou dobu, co jste přihlášení, vidět trvalé oznámení**
  *Enterprise Messenger – Connected and listening for messages*. Je to normální stav,
  ne chyba; zmizí po odhlášení.
- Oznámení o nových zprávách mají prioritu **High** (zvuk i vibrace). Přepínač zvuku ani
  oznámení se v aplikaci nenachází – spravujte je v
  *Nastavení systému › Aplikace › Enterprise messenger › Oznámení*.
- Při prvním spuštění aplikace požádá o **oprávnění k oznámením**.
  Když ho zamítnete, aplikace oznámení raději nezobrazí (nic dalšího vás neupozorní);
  povolte je ručně v nastavení systému.

---

### 12. Stav připojení a co znamená

Aplikace udržuje stálé spojení se serverem a **při výpadku se sama znovu připojuje**
(1 s, 2 s, 4 s, max. 10 s; pokud server spojení do 5 s opakovaně zavře, přepne aplikace
na opakování po 60 sekundách).

| Co vidíte                                           | Význam                                                           |
|-----------------------------------------------------|------------------------------------------------------------------|
| Normální rámeček vstupního pole                     | Připojeno, zprávy se odesílají.                                  |
| **Červený rámeček vstupního pole**                  | **Nepřipojeno** – zprávy teď odeslat nelze.                      |
| Hláška dole na obrazovce *Connected to server: …*   | Spojení se navázalo.                                             |
| Hláška dole na obrazovce *Server cannot be reached* | Server není dosažitelný (WiFi, VPN, vypnutý server, špatná síť). |
| *Server closed the connection (code …)*             | Server spojení ukončil (např. jiná registrace téhož účtu).       |
| Skok na přihlašovací obrazovku                      | Platnost přihlášení vypršela – přihlaste se znovu.               |

Aplikace navíc hlásí chyby dlouhými hláškami dole na obrazovce, např. *Not connected to server*,
*No channel key available - open a channel before sending*,
*Encryption keys are unavailable - open a channel after restarting the app*,
*You do not have permission to send messages in this channel*,
*Cannot reach <adresa>*, *Could not rotate the key of this channel*.

---

### 13. Řešení problémů

| Problém                                                                    | Řešení                                                                                                                                                                                                                                         |
|----------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Aplikace se k serveru nepřipojí, červený rámeček                           | Ověřte připojení k internetu. Pokud je server přímo u vás v kanceláři, musí být telefon ve stejné WiFi nebo síti a server musí běžet. Když je vše v pořádku a aplikace pořád nic nenajde, ozvěte se správci – aplikaci i server připravuje on. |
| *The server lives on this network, so the app needs Local network access…* | Povolte oprávnění *Přístup k místní síti / Poblíž zařízení* v nastavení systému (Android 17). Bez něj požadavky na server selhávají.                                                                                                           |
| *This device belongs to the account …*                                     | Nejdřív **Reset encryption identity** (pozor, smaže klíče – viz kapitola 10), pak se přihlaste jiným účtem.                                                                                                                                    |
| *This device cannot provide its encryption identity…*                      | Úložiště klíčů Androidu nefunguje. Restartujte telefon; pokud to přetrvává, je příčina v systému zařízení.                                                                                                                                     |
| Nevidím žádné servery ani kanály                                           | Správce serveru vás musí přidat do svého serveru a do kanálu – pošlete mu číslo svého účtu (Nastavení › **Your ID**). Nový účet má jen dlaždici *Direct Messages*, kde si ale psát už umíte.                                                   |
| Nemůžu vytvořit kanál ani přidat člena                                     | Tlačítka pro přidání vidí jen správce serveru.                                                                                                                                                                                                 |
| Nepřicházejí oznámení                                                      | Povolte oprávnění k oznámením; vypněte spořič baterie pro aplikaci; oznámení se záměrně nezobrazují pro kanál, který právě máte otevřený.                                                                                                      |
| Po přeinstalování nevidím staré zprávy                                     | Obnovte klíče ze zálohy (Nastavení → *Restore from backup*). Bez zálohy to bohužel nejde.                                                                                                                                                      |
| *Wrong passphrase* při obnově                                              | Zkontrolujte heslo a že jde o soubor `enterprise-messenger-keys.txt` z této aplikace.                                                                                                                                                          |
| Zpráva se „ztratila“                                                       | Při odpojení se zpráva nedostane do fronty – počkejte na normální rámeček a pošlete ji znovu.                                                                                                                                                  |
| Aplikace vypadne při otevření kanálu                                       | Restartujte aplikaci; pokud hlásí *Encryption keys are unavailable…*, klíče se musí znovu nastavit – obnovte je ze zálohy.                                                                                                                     |

---

### 14. Omezení a známé nedostatky

Verze 1.0 má místa, kde funkce zatím plně nefungují nebo chybí. Počítejte s nimi:

- **Žádné hledání lidí a žádné vyhledávání v historii zpráv.**
- **Žádný indikátor šifrování u zpráv**, žádná možnost ověřit klíč druhého uživatele
  ani nahlédnout na otisk svého klíče.
- **Žádné mazání, úpravy, přeposlání ani přílohy zpráv**, žádné reakce a žádná informace
  o tom, že vám kolega právě píše.
- **Z kanálu se nedá odejít** a **do probíhajícího rozhovoru 1:1 nelze přidat dalšího
  člověka** – v obou případech se ozvěte správci.
- **Na správce serveru nelze v aplikaci nikoho povýšit** a **zablokovat uživatele** umí jen
  hlavní správce celého serveru (tlačítka *Ban User* / *Unban User* u běžného správce
  selžou hláškou).
- **Oznámení místo názvu kanálu zobrazuje jeho číslo** (`Channel #<id>`).
- **Prázdný seznam rozhovorů 1:1 nemá žádnou vysvětlující hlášku.**
- **Žádné nastavení motivu, zvuků ani tichého režimu** v aplikaci.
- Některé hlášky se zatím zobrazují jen anglicky
  (např. *No members found*, *Manage User <id>*, *Display name updated*, texty oznámení);
  hlášky ze serveru jsou naopak česky.

---

### 15. Bezpečnost

- **Zprávy jsou šifrované.** Odemknout se dají jen ve vašem telefonu, ne na serveru –
  server vidí pouze nesrozumitelný text.
- **Klíče si aplikace vytvoří sama a potichu.** Nic nezadáváte, nic se vás neptá; jediné,
  co s nimi můžete dělat, je záloha, obnova a reset v Nastavení.
- **Klíče existují jen ve vašem telefonu.** Server je nezná a nedokáže je obnovit,
  proto je tak důležitá záloha klíčů.
- **Android 13 a novější** chrání klíče zabezpečeným úložištěm přímo v zařízení a nedá je
  vyjmout navenek. Na starších telefonech se aplikace spokojí se slabší ochranou, aby na nich
  vůbec fungovala – takový telefon je pak méně bezpečný.
- **Běžné zálohování Androidu klíče nepřenáší.** Po přeinstalování nebo výměně telefonu
  pomůže jedině záloha z Nastavení.
- **Aplikace je spojená jen s vaším firemním serverem.** Cíl se v aplikaci nedá změnit,
  takže vás nikdo nemůže přimět k přihlášení k cizímu serveru.
- **Jedno zařízení = jeden účet** – ochrana proti převzetí identity.
- **Důsledky, které si uvědomte:**
    - ztráta telefonu bez zálohy = **trvalá ztráta čitelnosti historie**,
    - zapomenuté heslo zálohy = záloha je k ničemu,
    - reset identity = nevratné smazání klíčů.
- **Doporučení:** vytvořte si zálohu klíčů hned, jak vstoupíte do prvního kanálu,
  uložte soubor i heslo na různá místa a zálohu opakujte po vstupu do nových kanálů.

---

*Uživatelská příručka k aplikaci Enterprise Messenger, verze 1.0. Popisuje chování
aktuální verze aplikace; pokud se chování vaší instalace liší, obraťte se na správce serveru.*


---

## Enterprise Messages – dokumentace serveru

<a id="sprava-serveru"></a>

### Část I – Příručka správce serveru

Tato příručka popisuje nasazení, konfiguraci a údržbu serveru Enterprise Messages a přípravu instalačního balíčku
mobilní aplikace. Je určena správci IT, který má přístup k hostitelskému počítači, může používat příkazový řádek a
spravovat síťové připojení. Ovládání mobilní aplikace je předmětem samostatné uživatelské příručky. Část II je určena
vývojářům a část III popisuje technické řešení serveru.

#### 1. Příprava prostředí

Před nasazením zajistěte:

- Docker Engine s pluginem Docker Compose nebo Docker Desktop.
- Připojení k internetu pro stažení závislostí a zdrojového kódu mobilní aplikace.
- Několik gigabajtů volného prostoru pro Docker obrazy, sestavení aplikace a databázi.
- IP adresu nebo DNS název serveru dostupný z mobilních zařízení a volný HTTPS port (výchozí `8443`).

Java, PostgreSQL, Gradle ani Android SDK nemusíte instalovat samostatně. Potřebné prostředí zajišťují Docker kontejnery.

Stáhněte nebo
naklonujte [serverový repozitář Enterprise Messages](https://github.com/mcDandy/enterprise-messages-server). Pokud jste
jej stáhli jako ZIP, rozbalte jej.

Spusťte Docker a otevřete terminál v hlavní složce projektu, která obsahuje soubory `compose.yaml` a `.env.example`.
Všechny následující příkazy spouštějte z této složky, pokud není uvedeno jinak. Příkazy Docker Compose jsou stejné na
Linuxu, macOS i Windows.

#### 2. Konfigurace serveru

Vytvořte soubor `.env` jako kopii souboru `.env.example`.

Linux a macOS:

```sh
cp .env.example .env
```

Windows (PowerShell):

```powershell
Copy-Item .env.example .env
```

Otevřete `.env` v textovém editoru a vyplňte následující položky. Pro každou použijte vlastní silnou hodnotu.

| Položka                 | Účel                                                                                |
|-------------------------|-------------------------------------------------------------------------------------|
| `DB_PASSWORD`           | Heslo databázového účtu.                                                            |
| `JWT_SECRET`            | Tajný klíč pro podepisování přihlašovacích tokenů (nejméně 32 bajtů náhodných dat). |
| `SWAGGER_PASSWORD`      | Heslo pro přístup k webové dokumentaci.                                             |
| `TLS_KEYSTORE_PASSWORD` | Heslo úložiště TLS klíče (nejméně 6 znaků).                                         |

Zvolte režim nasazení pomocí `EMS_PROFILE`. Výchozí režim `production` vyžaduje spravovaný TLS certifikát,
kterému důvěřuje systém Android (viz kapitola 7). Vývojový režim `development` je určen pouze pro vývoj, testování
a demonstraci; podporuje automaticky generované self-signed certifikáty.

Dále nastavte síťovou adresu serveru. Příklad lokálního vývojového serveru s adresou `192.168.1.100`:

```dotenv
EMS_PROFILE=development
TLS_HOST=192.168.1.100
HTTPS_PORT=8443
```

Nahraďte ukázkovou IP adresu skutečnou adresou serveru. Do `TLS_HOST` nezadávejte protokol ani číslo portu. Adresu
`localhost` nepoužívejte pro připojení z fyzických telefonů, protože na telefonu označuje samotný telefon. Ostatní
položky mohou při běžném nasazení zůstat ve výchozím stavu. Jejich význam je uveden v kapitole 9.

Povolte příchozí spojení na zvolený HTTPS port v hostitelském firewallu a zajistěte dostupnost serveru z klientské sítě,
případně prostřednictvím VPN. Docker Compose nenastavuje DNS ani VPN. Databáze je dostupná pouze v interní síti Dockeru.

**Důležité:** Soubor `.env` obsahuje tajné údaje. Nesdílejte jej s uživateli mobilní aplikace ani jej neukládejte do
veřejného repozitáře.

#### 3. Spuštění a kontrola serveru

Spusťte služby příkazem:

```sh
docker compose up -d --build
```

Docker Compose připraví databázi, ověří TLS certifikát (automaticky jej vytváří pouze ve vývojovém režimu),
připraví konfiguraci klienta, spustí backend a sestaví Android aplikaci včetně dokumentace. První sestavení může trvat déle kvůli stahování závislostí.

Stav služeb ověříte příkazem:

```sh
docker compose ps -a
```

| Služba          | Očekávaný stav po dokončení spuštění |
|-----------------|--------------------------------------|
| `db`            | Běží a je připravena (`healthy`).    |
| `backend`       | Běží (`Up`).                         |
| `cert-init`     | Úspěšně ukončena (`Exited (0)`).     |
| `client-config` | Úspěšně ukončena (`Exited (0)`).     |
| `apk-build`     | Úspěšně ukončena (`Exited (0)`).     |

Poslední tři služby jsou jednorázové. Nemají zůstat trvale spuštěné. Backend může být dostupný ještě před dokončením
sestavení mobilní aplikace.

Po spuštění backendu otevřete v prohlížeči například `https://192.168.1.100:8443/swagger-ui/index.html`. Použijte
vlastní adresu a port nastavené v `.env`. Přihlaste se jménem `swagger` a heslem `SWAGGER_PASSWORD`.

Při použití automaticky vytvořeného certifikátu může prohlížeč zobrazit bezpečnostní upozornění. Před udělením výjimky
ověřte, že se jedná o certifikát vašeho serveru.

#### 4. Distribuce mobilní aplikace

Průběh sestavení sledujte příkazem:

```sh
docker compose logs -f apk-build
```

Sledování ukončíte pomocí `Ctrl+C`, aniž byste zastavili sestavení.

Po úspěšném dokončení služby `apk-build` najdete výstup ve složce `dist` (nebo v adresáři nastaveném pomocí
`APK_OUTPUT_DIR`):

| Režim | Soubor | Ověřování TLS |
|-------|--------|---------------|
| `development` | `enterprise-messages.apk` | Systémové CA a vložený veřejný certifikát serveru. |
| `production` | `enterprise-messages-release-unsigned.apk` | Pouze systémové CA, bez vloženého certifikátu serveru. |

Vývojový APK je podepsaný ladicím klíčem a je určen pouze k demonstraci, vývoji a testování. Produkční APK je release
verze, kterou před instalací podepište samostatně spravovaným klíčem aplikace na důvěryhodném počítači. Soukromý TLS
klíč serveru nepoužívejte k podpisu APK. Postup s nástroji `zipalign` a `apksigner` je v README serveru v kapitole
Android APK distribution. Při aktualizacích používejte stejný podpisový klíč aplikace. Distribuujte pouze ověřený,
podepsaný produkční balíček důvěryhodným kanálem. Pro jednotlivé režimy používejte oddělené výstupní adresáře.

Uživatel může při instalaci potřebovat povolit instalaci aplikací z daného zdroje. Telefon musí mít síťový přístup k
serveru. Podrobnosti o používání aplikace jsou uvedeny v uživatelské příručce klienta.

##### Opětovné sestavení APK

Pokud se nemění adresa, port ani certifikát běžícího serveru, můžete znovu vytvořit instalační balíček a Android
JavaDoc:

```sh
docker compose run --rm client-config
docker compose run --rm --build --no-deps apk-build
```

Druhý příkaz spusťte pouze po úspěšném dokončení prvního. Při změně režimu, síťového nastavení nebo certifikátu postupujte podle
kapitoly 7.

#### 5. Přístup k dokumentaci

Následující stránky jsou dostupné prostřednictvím HTTPS na adrese a portu serveru. Tabulka používá příklad z kapitoly 2.

| Dokumentace           | Adresa                                                  |
|-----------------------|---------------------------------------------------------|
| REST API (Swagger UI) | `https://192.168.1.100:8443/swagger-ui/index.html`      |
| Backend JavaDoc       | `https://192.168.1.100:8443/javadoc/index.html`         |
| Android JavaDoc       | `https://192.168.1.100:8443/android-javadoc/index.html` |

Všechny stránky používají přihlašovací jméno `swagger` a heslo z položky `SWAGGER_PASSWORD` v `.env`. Android JavaDoc je
dostupný až po úspěšném dokončení služby `apk-build`.

#### 6. Běžná správa serveru

| Činnost                                   | Příkaz                           |
|-------------------------------------------|----------------------------------|
| Zobrazení stavu služeb                    | `docker compose ps -a`           |
| Sledování protokolu backendu              | `docker compose logs -f backend` |
| Restart backendu                          | `docker compose restart backend` |
| Zastavení nasazení                        | `docker compose down`            |
| Opětovné spuštění                         | `docker compose up -d`           |
| Sestavení a spuštění po změně konfigurace | `docker compose up -d --build`   |

Data PostgreSQL se uchovávají v trvalém Docker svazku (`postgres_data`) i po zastavení nasazení. Používejte stále stejný
název Compose projektu.

**Varování:** Nepoužívejte `docker compose down -v` ani `docker compose down --volumes`, pokud chcete zachovat databázi.
Tyto příkazy mohou odstranit její data.

Příkaz `restart` nenačítá změny konfigurace z `.env`. Při změně adresy, portu nebo certifikátu postupujte podle kapitoly

7.

#### 7. Změna adresy serveru a obnova certifikátu

V režimu `development` server při prvním spuštění automaticky vytvoří certifikát podepsaný vlastním klíčem
(self-signed) s platností 90 dní. V produkčním režimu se certifikát nikdy automaticky nevytváří ani nenahrazuje.
Při dalším spuštění služby `cert-init` ověří jeho platnost a shodu s nastavenou adresou. Neplatný nebo nevyhovující
certifikát vytvořený aplikací standardně nahradí. Certifikát se neobnovuje průběžně za běhu serveru.

Chcete-li změnit adresu či port, upravte `TLS_HOST` nebo `HTTPS_PORT` v `.env`. Při obnově certifikátu se stejnou
adresou tyto položky měnit nemusíte. Při změně režimu nastavte `EMS_PROFILE` a připravte odpovídající TLS adresář.
V produkci před obnovou nahraďte spravované úložiště certifikátem s platným řetězcem. Poté spusťte:

```sh
docker compose down
docker compose up -d --build
docker compose logs -f apk-build
```

Po dokončení sestavení znovu zkontrolujte stav služeb a předejte uživatelům aktualizovaný APK soubor. Dříve
nainstalované aplikace se automaticky nepřekonfigurují. Obnovu plánujte před vypršením certifikátu, abyste omezili
výpadek komunikace.

##### Použití vlastního certifikátu

V režimu `production` uložte PKCS#12 úložiště pod názvem `keystore.p12` do složky `certs` (nebo do adresáře určeného
položkou `TLS_CERTS_DIR`). Úložiště musí obsahovat klíč, certifikát vystavený certifikační autoritou a potřebné mezilehlé
certifikáty s aliasem `ems-backend` a heslem `TLS_KEYSTORE_PASSWORD`.

Produkční režim odmítne chybějící či self-issued serverový certifikát a kontroluje jeho časovou platnost a SAN. Tato
kontrola sama o sobě neověřuje důvěru systému Android v celý certifikační řetězec. Správce musí ověřit, že certifikátu
klient důvěřuje, a připojení otestovat. Produkční režim nikdy nenahrazuje certifikát bez ohledu na hodnotu
`TLS_AUTO_REGENERATE_DEV_CERT`. Po výměně certifikátu použijte výše uvedený postup zastavení a opětovného spuštění.

Soukromý klíč ani úložiště `keystore.p12` neposkytujte uživatelům aplikace.

#### 8. Aktualizace a zálohování

Před aktualizací serveru zastavte backend a vytvořte zálohu PostgreSQL. Uchovávejte také zabezpečenou kopii `.env` a TLS
klíčů. Aktualizace databáze nesmí probíhat souběžně s běžícím backendem.

Následující postup vytvoří databázovou zálohu při výchozím názvu databáze a uživatele `nnpro`:

```sh
docker compose stop backend
docker compose up -d db
```

Ověřte, že služba `db` je připravena (`docker compose ps -a`), a spusťte:

```sh
docker compose exec -T db pg_dump -U nnpro -d nnpro -Fc -f /tmp/ems-backup.dump
docker compose cp db:/tmp/ems-backup.dump ./ems-backup.dump
```

Druhý příkaz spusťte až po úspěšném dokončení prvního. Zkontrolujte, že záložní soubor vznikl, a bezpečně jej uložte pod
jedinečným názvem mimo projekt. Pravidelně ověřujte obnovitelnost záloh v odděleném prostředí.

Po získání nové verze serverového repozitáře proveďte databázové migrace:

```sh
docker compose --profile migrate run --rm migrate
```

Migrační služba rozpozná existující strukturu databáze a provede potřebné změny. Pokud skončí chybou, backend
nespouštějte a nejprve vyřešte příčinu. Podrobnosti o jednotlivých migracích obsahuje `DATABASE_README.md` v serverovém
repozitáři.

Po úspěšné migraci spusťte aktualizované služby:

```sh
docker compose up -d --build
```

Ověřte jejich stav stejně jako při prvním spuštění a podle potřeby distribuujte nový APK soubor. Při samotném vytvoření
zálohy bez aktualizace můžete backend opět spustit příkazem `docker compose start backend`.

##### Přístup k databázi

PostgreSQL 17 s rozšířením PGMQ běží ve službě `db`. Při výchozím nasazení je databáze i databázový účet pojmenován
`nnpro`. Databáze nemá port publikovaný na hostiteli. Konzoli PostgreSQL otevřete příkazem:

```sh
docker compose exec db psql -U nnpro -d nnpro
```

Konzoli ukončíte příkazem `\q`. Volitelně lze spustit webový nástroj Adminer:

```sh
docker compose --profile tools up -d adminer
```

Na hostitelském počítači otevřete `http://localhost:8081` (výchozí port). Vyberte PostgreSQL, jako server zadejte `db`,
uživatele a databázi `nnpro` a heslo z `DB_PASSWORD`. Adminer je pomocný nástroj, který není nutný pro běžný provoz.

```sh
docker compose --profile tools stop adminer
```

Přímé zásahy do databáze mohou porušit konzistenci aplikace; před změnami vytvořte zálohu.

#### 9. Přehled konfigurace `.env`

Soubor `.env.example` slouží jako šablona. Položky s předřazeným znakem `#` jsou zakomentované; pokud chcete nastavit
vlastní hodnotu, odstraňte tento znak. Při běžném nasazení stačí vyplnit čtyři povinné tajné údaje a nastavit adresu
serveru, případně port (viz kapitola 2). Ostatní nastavení měňte pouze v případě potřeby.

##### Síť a TLS

| Položka                        | Výchozí hodnota | Význam                                                                                                     |
|--------------------------------|-----------------|------------------------------------------------------------------------------------------------------------|
| `EMS_PROFILE`                  | `production`    | `development` pro lokální self-signed TLS a debug APK; `production` pro spravovaný TLS a release APK. |
| `TLS_HOST`                     | `localhost`     | IP adresa nebo DNS název, který používají klienti. Pro fyzické telefony nastavte dostupnou adresu serveru. |
| `HTTPS_PORT`                   | `8443`          | HTTPS port publikovaný na hostiteli a používaný klienty.                                                   |
| `HTTPS_BIND_IP`                | `0.0.0.0`       | Adresa hostitelského rozhraní pro příjem spojení; výchozí hodnota povoluje všechna IPv4 rozhraní.          |
| `SERVER_PORT`                  | `8443`          | Interní port backendu v kontejneru.                                                                        |
| `TLS_CERTS_DIR`                | `./certs`       | Adresář úložiště soukromého klíče a veřejného certifikátu.                                                 |
| `TLS_AUTO_REGENERATE_DEV_CERT` | `true`          | Pouze ve vývojovém režimu: automatická náhrada neplatného nebo adresně nevyhovujícího certifikátu vytvořeného aplikací.               |

Při změně veřejného portu použijte `HTTPS_PORT`, nikoliv `SERVER_PORT`. Například při `HTTPS_PORT=8447` a
`SERVER_PORT=8443` Docker přesměruje požadavky z portu 8447 na port 8443 uvnitř kontejneru. Adresu `0.0.0.0`
nepoužívejte jako `TLS_HOST`.

##### Mobilní aplikace

| Položka              | Výchozí hodnota | Význam                                                               |
|----------------------|-----------------|----------------------------------------------------------------------|
| `ANDROID_CLIENT_REF` | `main`          | Větev, značka nebo konkrétní commit zdrojového kódu Android klienta. |
| `APK_OUTPUT_DIR`     | `./dist`        | Adresář výstupů sestavení APK a Android JavaDoc.                     |

Pro opakovatelné sestavení klienta nastavte `ANDROID_CLIENT_REF` na konkrétní commit.

##### Databáze a autentizace

| Položka                            | Výchozí hodnota                   | Význam                                                                        |
|------------------------------------|-----------------------------------|-------------------------------------------------------------------------------|
| `DB_URL`                           | `jdbc:postgresql://db:5432/nnpro` | Adresa databáze z pohledu backendu.                                           |
| `DB_USERNAME`                      | `nnpro`                           | Databázový účet backendu.                                                     |
| `DB_PASSWORD`                      | Povinná                           | Heslo databázového účtu.                                                      |
| `JWT_SECRET`                       | Povinná                           | Tajný klíč k podepisování JWT tokenů.                                         |
| `SWAGGER_PASSWORD`                 | Povinná                           | Heslo k webové dokumentaci.                                                   |
| `TLS_KEYSTORE_PASSWORD`            | Povinná                           | Heslo úložiště TLS klíče.                                                     |
| `JWT_EXPIRATION`                   | `3600000`                         | Doba platnosti autentizačního tokenu v milisekundách (1 hodina).              |
| `REGISTRATION_USERNAME_MIN_LENGTH` | `3`                               | Minimální délka uživatelského jména.                                          |
| `REGISTRATION_USERNAME_MAX_LENGTH` | `50`                              | Maximální délka uživatelského jména.                                          |
| `REGISTRATION_PASSWORD_MIN_LENGTH` | `6`                               | Minimální délka hesla při registraci.                                         |
| `SPRING_APPLICATION_NAME`          | `enterprise-messages-server`      | Název aplikace Spring Boot.                                                   |
| `SPRING_JPA_HIBERNATE_DDL_AUTO`    | `validate`                        | Kontrola shody databázového schématu s mapováním entit.                       |
| `SPRING_JPA_OPEN_IN_VIEW`          | `false`                           | Neponechává JPA kontext otevřený po celou dobu zpracování webového požadavku. |

Při standardním nasazení ponechte `DB_URL` a `DB_USERNAME` beze změny. Vestavěná databázová služba a migrační nástroje
používají databázi i účet `nnpro`. Pouhá změna hesla v `.env` nemění heslo již inicializované databáze. Schéma se
aktualizuje migračními skripty, nikoliv automatickým přepisováním pomocí Hibernate.

##### Limity provozu a zpracování požadavků

Následující hodnoty slouží k pokročilému nastavení serveru. Pro běžný provoz ponechte výchozí hodnoty.

| Položka                                                     | Výchozí hodnota | Význam                                                             |
|-------------------------------------------------------------|-----------------|--------------------------------------------------------------------|
| `API_MAX_REQUEST_BODY_BYTES`                                | `1048576`       | Nejvyšší povolená velikost těla HTTP požadavku (1 MiB).            |
| `API_MAX_CONCURRENT_REQUESTS`                               | `128`           | Limit současně zpracovávaných HTTP požadavků.                      |
| `WS_MAX_CONCURRENT_MESSAGES`                                | `32`            | Limit současně zpracovávaných WebSocket zpráv.                     |
| `WS_MAX_CONNECTIONS`                                        | `2000`          | Maximální počet WebSocket spojení.                                 |
| `SPRING_JACKSON_DESERIALIZATION_FAIL_ON_UNKNOWN_PROPERTIES` | `true`          | Odmítnutí neznámých vlastností v JSON.                             |
| `SPRING_JACKSON_DESERIALIZATION_FAIL_ON_TRAILING_TOKENS`    | `true`          | Odmítnutí dalších tokenů za načtenou hodnotou JSON.                |
| `SPRING_JACKSON_MAPPER_ALLOW_COERCION_OF_SCALARS`           | `false`         | Zákaz automatické konverze skalárních hodnot při deserializaci.    |
| `SPRING_JACKSON_READ_STRICT_DUPLICATE_DETECTION`            | `true`          | Odmítnutí duplicitních klíčů JSON.                                 |
| `SERVER_TOMCAT_THREADS_MAX`                                 | `200`           | Maximální počet pracovních vláken Tomcatu.                         |
| `SERVER_TOMCAT_THREADS_MIN_SPARE`                           | `10`            | Minimální počet připravených vláken.                               |
| `SERVER_TOMCAT_MAX_CONNECTIONS`                             | `8192`          | Maximální počet spojení Tomcatu.                                   |
| `SERVER_TOMCAT_ACCEPT_COUNT`                                | `100`           | Délka fronty čekajících spojení při dosažení limitu.               |
| `SERVER_TOMCAT_CONNECTION_TIMEOUT`                          | `20s`           | Časový limit při čekání na požadavek po navázání spojení.          |
| `SERVER_TOMCAT_KEEP_ALIVE_TIMEOUT`                          | `20s`           | Čas čekání na další požadavek v trvalém HTTP spojení.              |
| `SERVER_TOMCAT_MAX_KEEP_ALIVE_REQUESTS`                     | `100`           | Maximální počet požadavků v jednom trvalém HTTP spojení.           |
| `SERVER_MAX_HTTP_REQUEST_HEADER_SIZE`                       | `16KB`          | Limit velikosti řádku požadavku a HTTP hlaviček.                   |
| `SERVER_TOMCAT_MAX_PARAMETER_COUNT`                         | `100`           | Maximální počet zpracovaných parametrů požadavku.                  |
| `SERVER_TOMCAT_MAX_HTTP_FORM_POST_SIZE`                     | `1MB`           | Limit zpracovávaných formulářových dat POST.                       |
| `SERVER_TOMCAT_MAX_SWALLOW_SIZE`                            | `1MB`           | Limit dat, která Tomcat dočte při přerušeném zpracování požadavku. |
| `SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE`                | `20`            | Maximální počet databázových spojení v poolu.                      |
| `SPRING_DATASOURCE_HIKARI_MINIMUM_IDLE`                     | `5`             | Cílový minimální počet nevyužitých databázových spojení.           |
| `SPRING_DATASOURCE_HIKARI_CONNECTION_TIMEOUT`               | `5000`          | Maximální čekání na databázové spojení v milisekundách.            |
| `SPRING_DATASOURCE_HIKARI_VALIDATION_TIMEOUT`               | `1000`          | Časový limit ověření databázového spojení v milisekundách.         |

##### Více nezávislých nasazení

| Položka                    | Výchozí hodnota                 | Význam                                                              |
|----------------------------|---------------------------------|---------------------------------------------------------------------|
| `COMPOSE_PROJECT_NAME`     | Název projektu odvozený Compose | Identita projektu, podle níž se oddělují sítě a pojmenované svazky. |
| `BACKEND_CONTAINER_NAME`   | `ems-server`                    | Název kontejneru backendu.                                          |
| `DB_CONTAINER_NAME`        | `ems-db`                        | Název databázového kontejneru.                                      |
| `CERT_INIT_CONTAINER_NAME` | `cert-init`                     | Název kontejneru pro přípravu certifikátu.                          |

Pro více nezávislých nasazení na jednom počítači použijte samostatné kopie repozitáře, jedinečné názvy Compose projektů
a všech tří uvedených kontejnerů, rozdílné HTTPS porty, vlastní adresáře certifikátů a výstupů APK a samostatné tajné
údaje.

Příklad doplňkové konfigurace `.env` pro jedno z nasazení:

```dotenv
COMPOSE_PROJECT_NAME=company_a
BACKEND_CONTAINER_NAME=company_a-ems-server
DB_CONTAINER_NAME=company_a-db
CERT_INIT_CONTAINER_NAME=company_a-cert-init
TLS_HOST=192.168.1.100
HTTPS_PORT=18443
TLS_CERTS_DIR=./certs/company_a
APK_OUTPUT_DIR=./dist/company_a
```

Příkazy spouštějte v příslušné složce projektu. Neměňte název Compose projektu existujícího nasazení bez plánované
migrace dat: nový název vybere jiný databázový svazek. Pokud výjimečně sdílíte jednu kopii repozitáře, sestavení APK
nesmí probíhat souběžně, protože sdílejí adresář `client-config/`.

#### 10. Řešení problémů

| Problém                                                         | Doporučený postup                                                                                                                                                                                      |
|-----------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Server není dostupný.                                           | Zkontrolujte stav služeb, adresu, HTTPS port, firewall a síťovou dostupnost. Prohlédněte protokol backendu pomocí `docker compose logs backend`.                                                       |
| Služba pro sestavení APK skončila chybou.                       | Zkontrolujte `docker compose logs cert-init client-config apk-build`, dostupnost internetu a volné místo.                                                                                              |
| Ve složce `dist` není nový APK soubor.                          | Ověřte dokončení `apk-build`. Výstupy se exportují až po úspěšném sestavení aplikace i JavaDoc. Zkontrolujte také `APK_OUTPUT_DIR`.                                                                    |
| Android odmítá instalační balíček.                              | Ověřte podporovanou verzi Androidu a oprávnění k instalaci. Odlišný podpis starší aplikace může bránit aktualizaci. Před případnou odinstalací počítejte se ztrátou lokálních dat a šifrovacích klíčů. |
| Mobilní aplikace se nepřipojí po změně adresy nebo certifikátu. | Ověřte dostupnost serveru a použijte nově sestavený APK podle kapitoly 7.                                                                                                                              |
| Android JavaDoc vrací HTTP 404.                                 | Ověřte úspěšné dokončení `apk-build` a existenci `android-javadoc/index.html` ve výstupním adresáři.                                                                                                   |
| Databáze po aktualizaci není kompatibilní.                      | Zastavte backend, ověřte zálohu a postupujte podle pokynů pro migraci databáze. Databázový svazek nemažte.                                                                                             |

---

<a id="vyvojarska-prirucka"></a>

### Část II – Vývojářská příručka

Tato část je určena vývojářům se znalostí Java, Gradle a Docker Compose. Popisuje lokální vývoj a ověřování aplikace.
Následující postupy nepoužívejte na produkční databázi.

#### 11. Vývojové prostředí s automatickým restartem (hot reload)

Pro automatickou kompilaci změněných zdrojových souborů a restart Spring Boot aplikace je připravena konfigurace
`compose.dev.yaml`. Vyžaduje Docker Compose s podporou Watch (2.22 nebo novější).

V samostatné vývojové kopii projektu nastavte `.env` podle části I a zvolte `EMS_PROFILE=development`. Pokud současně provozujete jiný server, nastavte
odlišné názvy projektu a kontejnerů, HTTPS port, adresář certifikátů a výstupů APK podle kapitoly 9. Vývojový režim bez
izolace používá stejnou databázi jako běžné nasazení ve stejné kopii projektu.

```sh
docker compose -f compose.yaml -f compose.dev.yaml --profile dev up --build --watch
```

Terminál ponechte otevřený. Po spuštění backendu upravte a uložte soubor `.java` ve složce `src/`. Compose Watch předá
změnu službě `dev-compiler`, Gradle zdrojový kód překompiluje a Spring Boot DevTools restartuje aplikaci. Není nutné
znovu sestavovat Docker obraz při každé úpravě Java kódu. Změnu ověřte přes odpovídající HTTPS rozhraní.

Z jiného terminálu lze sledovat protokol obou služeb:

```sh
docker compose -f compose.yaml -f compose.dev.yaml --profile dev logs -f backend dev-compiler
```

Vývojový režim ukončete pomocí `Ctrl+C` a případně odstraňte jeho kontejnery příkazem:

```sh
docker compose -f compose.yaml -f compose.dev.yaml --profile dev down
```

Používejte stejný název Compose projektu a konfigurační soubor jako při spuštění. Chybnou kompilaci je nutné opravit;
změny závislostí, `build.gradle`, Dockerfile nebo nastavení Compose vyžadují nové sestavení či restart. JavaDoc backendu
se v režimu `bootRun` neposkytuje jako zabalená dokumentace; použijte lokální výstup z kapitoly 14.

#### 12. Ukázková data (seed)

Soubor `database/seeds/dev_seed.sql` vytváří tři ukázkové uživatele, jeden organizační server, tři kanály a členství.
Lze jej spustit opakovaně bez vytváření duplicit.

| Uživatelské jméno | Heslo         |
|-------------------|---------------|
| `demo_alice`      | `DevTest123!` |
| `demo_bob`        | `DevTest123!` |
| `demo_carol`      | `DevTest123!` |

Hesla jsou v databázi uložena jako BCrypt hashe. Seed nevytváří použitelné E2EE klíče; klienti musí zaregistrovat
vlastní klíče před šifrovanou komunikací.

Při spuštění vývojového režimu se seed provede automaticky službou `dev-seed` před startem backendu. Běžné nasazení
ukázková data nevkládá. Samotné naplnění vývojové databáze bez spuštění backendu lze provést příkazem:

```sh
docker compose -f compose.yaml -f compose.dev.yaml --profile dev up -d dev-seed
```

**Nikdy neprovádějte seed na produkční databázi.** Pokud chcete seed otestovat ručně, použijte samostatný dočasný
projekt a jiný port testovací databáze. Následující příkazy předpokládají volný port 55439.

Linux a macOS:

```sh
export TEST_DB_HOST_PORT=55439
docker compose -p nnpro-seed --profile test up -d --wait db-test
docker compose -p nnpro-seed --profile test exec -T db-test psql -X -v ON_ERROR_STOP=1 -U nnpro -d nnpro_test < database/seeds/dev_seed.sql
```

Windows (PowerShell):

```powershell
$env:TEST_DB_HOST_PORT = '55439'
docker compose -p nnpro-seed --profile test up -d --wait db-test
Get-Content -Raw .\database\seeds\dev_seed.sql | docker compose -p nnpro-seed --profile test exec -T db-test psql -X -v ON_ERROR_STOP=1 -U nnpro -d nnpro_test
```

Po dokončení práce s ukázkovými daty lze dočasný projekt včetně jeho databáze odstranit:

```sh
docker compose -p nnpro-seed --profile test down --volumes
```

Nakonec případně odstraňte dočasnou proměnnou prostředí (`unset TEST_DB_HOST_PORT` na Linuxu/macOS,
`Remove-Item Env:TEST_DB_HOST_PORT` v PowerShellu). Příkaz `down --volumes` používejte výhradně pro tento jednorázový
projekt, jehož data již nepotřebujete.

#### 13. Spouštění automatizovaných testů

Testy využívají samostatnou databázi PostgreSQL 17 s PGMQ, službu `db-test` a svazek `pgmq_test_data`. Profil `test`
není součástí běžného nasazení. Testovací databáze nesmí obsahovat provozní data.

##### Spuštění všech testů v Dockeru

Z hlavní složky projektu spusťte:

```sh
docker compose -p nnpro-gradle-check --profile test run --rm --build tests
```

Compose připraví testovací databázi, provede potřebné migrace a spustí Gradle testy. Název projektu `nnpro-gradle-check`
odděluje testovací data od ostatních nasazení. Pokud je testovací port obsazený, nastavte před spuštěním jiný volný
`TEST_DB_HOST_PORT` v prostředí nebo `.env`.

Po dokončení a vyhodnocení výsledků testů lze odstranit izolovaný testovací projekt:

```sh
docker compose -p nnpro-gradle-check --profile test down --volumes
```

Tím se odstraní i jeho testovací databáze. Opětovné použití databáze po předchozích testech může způsobit konflikty
unikátních hodnot. Nikdy tento příkaz nepoužívejte na projekt s provozní databází.

##### Spuštění testů z IntelliJ IDEA

Spusťte testovací databázi a migrační službu:

```sh
docker compose --profile test up -d db-test migrate-test
docker compose --profile test ps -a
```

Ověřte úspěšné ukončení `migrate-test` a spusťte testy prostřednictvím Gradle v IntelliJ IDEA. Pro místní spuštění
Gradle je nutné JDK 21.

| Konfigurace         | Výchozí hodnota                                |
|---------------------|------------------------------------------------|
| `TEST_DB_URL`       | `jdbc:postgresql://localhost:55432/nnpro_test` |
| `TEST_DB_USERNAME`  | `nnpro`                                        |
| `TEST_DB_PASSWORD`  | `nnpro_local_test`                             |
| `TEST_DB_HOST_PORT` | `55432`                                        |

`TEST_DB_HOST_PORT` určuje port testovací databáze publikovaný na hostiteli; při změně upravte také `TEST_DB_URL` pro
lokální Gradle testy. `TEST_DB_PASSWORD` nastavuje heslo testovací databáze; použijte shodnou hodnotu v Compose i v
testovacím prostředí. `TEST_DB_URL` a `TEST_DB_USERNAME` jsou přepisy konfigurace testovacího procesu. Regresní testy
migrace 006 potřebují oprávnění `CREATEDB` a vytvářejí dočasné databáze s náhodnými názvy.

##### Spuštění vybraných testů

Linux a macOS:

```sh
./gradlew test --tests "*ChannelMembershipRestApiIntegrationTest"
./gradlew test --tests "*KeyRotationServiceUnitTest"
```

Windows (PowerShell):

```powershell
.\gradlew.bat test --tests "*ChannelMembershipRestApiIntegrationTest"
.\gradlew.bat test --tests "*KeyRotationServiceUnitTest"
```

Integrační testy vyžadující databázi spouštějte s připraveným testovacím prostředím. Test
`PostgresUserQueueIntegrationTest` ověřuje mimo jiné oddělení front jednotlivých příjemců, přenos rámců, časové limity
viditelnosti a potvrzování zpráv. Databázové integrační a migrační testy kontrolují použití určené testovací databáze.

#### 14. Generování JavaDoc

Při standardním Docker sestavení se dokumentace generuje automaticky. Vývojář může vytvořit JavaDoc backendu také
lokálně pomocí JDK 21 a Gradle Wrapperu.

Linux a macOS:

```sh
./gradlew javadoc
```

Windows (PowerShell):

```powershell
.\gradlew.bat javadoc
```

Výsledek otevřete přímo ze souboru `build/docs/javadoc/index.html`. Android JavaDoc se generuje úlohou
`:app:generateJavadocs` při sestavení klienta službou `apk-build` a je dostupný i lokálně v
`dist/android-javadoc/index.html` (při výchozím `APK_OUTPUT_DIR`).

#### 15. Ruční export konfigurace Android klienta

Při běžném nasazení nejsou následující kroky nutné. Slouží pro vývojáře, kteří sestavují klienta samostatně.

Nastavte `EMS_PROFILE`, `TLS_HOST` a `HTTPS_PORT` podle cílového serveru. Služba `client-config` exportuje veřejnou konfiguraci z
aktuálního certifikátu:

```sh
docker compose run --rm client-config
```

Alternativně lze po vytvoření souboru `certificate.pem` službou `cert-init` použít lokální JDK 21 a Gradle Wrapper:

```sh
./gradlew exportClientConfig
```

Na Windows použijte `.\gradlew.bat exportClientConfig`. Pro vlastní konfigurační soubor a výstupní adresář lze použít
parametry `-PclientConfigEnv=.env.firma_a` a `-PclientConfigOutput=client-config/firma_a`.

Výchozí export obsahuje:

| Soubor                                               | Obsah                                       |
|------------------------------------------------------|---------------------------------------------|
| `client-config/android/res/values/server_config.xml` | Režim, adresa serveru, port a URL pro HTTPS a WSS. |
| `client-config/android/res/raw/devserver.crt`        | Veřejný certifikát serveru ve formátu PEM (pouze `development`).  |

Při ručním sestavení klienta použijte tyto prostředky bez duplicitních definic. Vývojový certifikát patří pouze do
`app/src/debug/res/raw/`, nikoliv do `src/main`. Produkční sestavení neobsahuje vývojový certifikát. Nikdy do klientského repozitáře
nevkládejte soukromý klíč ani `keystore.p12`. Služba `apk-build` používá vlastní dočasnou kopii klientského repozitáře,
takže neupravuje lokální zdrojový kód vývojáře.

---

<a id="technicka-dokumentace"></a>

### Část III – Technická dokumentace

#### 16. Databáze a historie migrací

Backend využívá PostgreSQL 17 s rozšířením PGMQ (Docker obraz `ghcr.io/pgmq/pg17-pgmq:v1.10.0`). Soubor
`database/schema.sql` inicializuje pouze nový databázový svazek. Hibernate kontroluje schéma pomocí `ddl-auto=validate`;
změny existujících databází provádí migrační služba podle kapitoly 8.

Skript `scripts/migrate-db.sh` rozpoznává aktuální strukturu podle tabulek a sloupců a provádí chybějící migrace v
pořadí:

| Migrace | Změna                                                                                                           |
|---------|-----------------------------------------------------------------------------------------------------------------|
| 001     | Sjednocení sloupců `app_user` (pouze pro schémata před 003).                                                    |
| 002     | Přejmenování tabulek kanálů, změna potvrzení zpráv a archivace původních potvrzení do `message_receipt_legacy`. |
| 003     | Odstranění `fcm_token` a `key_hash`, přechod verzí klíčů na UUID.                                               |
| 004     | Vytvoření původních tabulek čekajících E2EE operací.                                                            |
| 005     | Přechod na fronty PGMQ.                                                                                         |
| 006     | Vytvoření samostatné fronty pro každého uživatele a převod rámců ze sdílené fronty.                             |
| 007     | Přesun stavu doručení a přečtení do `message_channel_member`; stav bývalých členů se nepřenáší.                 |

Migrační služba přeskočí změny, které jsou již ve schématu přítomny. Při neznámém nebo částečně migrovaném schématu
skončí chybou. Migrace 002–005 a 007 nespouštějte ručně opakovaně.

Migrace 003 přiděluje historickým klíčům nová UUID; původní číselné verze nelze přímo převést na nová UUID bez
aktualizace mapování klienta. Migrace 005 vyžaduje prázdné původní tabulky čekajících operací (`channel_key_pending`,
`channel_rotation_pending`), protože samotný šifrovaný obsah nelze automaticky převést na kompletní WebSocket pakety.
Migrace 006 obdobně kontroluje, zda nezůstaly nezpracované starší rotační operace nebo archivované zprávy.

#### 17. Komunikační rozhraní serveru

Server poskytuje REST API přes HTTPS a binární WebSocket komunikaci přes `/wss`. Obě rozhraní používají nakonfigurovanou
adresu a port. REST API lze procházet pomocí Swagger UI (kapitola 5); podrobnosti implementace jsou dostupné v JavaDoc.
Následující příklady popisují rozhraní pro historii zpráv a přenos šifrované zprávy.

##### Historie zpráv (REST API)

| Metoda a cesta                                          | Účel                                      |
|---------------------------------------------------------|-------------------------------------------|
| `GET /api/channels/{channelId}/messages/recent`         | Vrátí posledních 50 zpráv jako pole JSON. |
| `GET /api/channels/{channelId}/messages?page=0&size=50` | Vrátí stránku historie zpráv.             |

Parametr `page` se čísluje od nuly, výchozí `size` je 50 a povolený rozsah je 1–100. Zprávy jsou řazeny sestupně podle
`id`. Neplatné hodnoty parametrů způsobí HTTP 400. Vlastní řazení není podporováno.

Stránkované rozhraní vrací Spring Data `Slice`, který obsahuje například `content`, `number`, `size`,
`numberOfElements`, `first` a `last`. Celkový počet zpráv se nepočítá. Další stránku klient vyžádá, pokud `last` není
`true`.

##### Přenos šifrované zprávy (WebSocket)

Každý binární rámec začíná jednobajtovým identifikátorem typu paketu. Pro typ `CHAT_MESSAGE_ENC` (`0x01`) následují
čtyři bajty identifikátoru kanálu (neznaménkové číslo, big-endian) a za nimi šifrovaný obsah zprávy. Odesílatel musí být
členem příslušného kanálu. Server ukládá šifrovaný obsah zprávy a kompletní paket zařazuje do front ostatních členů
kanálu.

#### 18. Trvalé uživatelské fronty (PGMQ)

Každý uživatel má vlastní frontu `ems_user_<id>`. Databázový trigger ji vytváří při registraci uživatele; migrace 006
zajišťuje její vytvoření i pro dříve registrované uživatele.

Implementace `PostgresUserQueue` ukládá kompletní binární WebSocket rámec zakódovaný pomocí Base64 do struktury JSONB.
Fronta nemusí znát strukturu obsahu paketu ani kanálu. Čtení je odděleno podle jednotlivých uživatelských front, nikoliv
filtrováním jedné sdílené fronty. Identifikátory zpráv PGMQ jsou lokální pro konkrétní frontu, proto je pro identifikaci
položky potřeba také ID uživatele.

PGMQ zajišťuje trvalé uložení paketů. Aplikační služby rozhodují o jejich zařazení, odeslání, opakování a potvrzení.
Úspěšný zápis do WebSocket spojení sám o sobě neznamená potvrzené doručení zprávy klientovi.

#### 19. Ochrana a limity provozu

Server omezuje velikost požadavků, počet současně zpracovávaných operací a počet spojení. Výchozí konfigurace je uvedena
v kapitole 9. Doplňující pevné limity zahrnují:

- délku URL do 4 KiB, řádek požadavku a hlavičky dohromady do 16 KiB, nejvýše 100 hlaviček a 100 zpracovaných parametrů;
- odmítnutí opakovaných parametrů dotazu a duplicitních jednoznačných či bezpečnostních hlaviček;
- JSON v UTF-8 (`application/json` nebo `application/*+json`) bez komprimovaných těl požadavků;
- krátkodobou kapacitu až 240 HTTP požadavků na adresu klienta s doplňováním 20 požadavků za sekundu;
- krátkodobou kapacitu až 240 WebSocket paketů na adresu klienta s doplňováním 20 paketů za sekundu a ukončení nečinných
  WebSocket spojení po 30 minutách.

Při nasazení za reverzní proxy je nutné předávat HTTPS požadavky i WebSocket upgrade a nastavit klientům skutečně
dostupnou adresu a port. Soukromé TLS klíče, JWT tajné údaje a databázové zálohy musí zůstat chráněny.
