# Aufgabe 2.1 — Äquivalenzklassenbildung & Grenzwertanalyse für `Shop#accept`

## Die zu testende Methode

```java
public boolean accept(Order o) {
    if (o.getBicycleType() == Type.GRAVEL) return false;                 // (1)
    if (o.getBicycleType() == Type.EBIKE)  return false;                 // (2)
    if (pendingOrders.stream()
            .anyMatch(x -> x.getCustomer().equals(o.getCustomer())))      // (3)
        return false;
    if (pendingOrders.size() > 4) return false;                          // (4)

    return pendingOrders.add(o);                                         // (5)
}
```

Ein neuer Auftrag wird **nur dann angenommen** (`true`), wenn **alle** vier Ablehnungs­bedingungen
*nicht* zutreffen. Andernfalls wird er abgelehnt (`false`).

Drei Eingangsgrößen bestimmen das Ergebnis:

1. der **Fahrradtyp** des neuen Auftrags `o.getBicycleType()`,
2. ob bereits ein **offener Auftrag desselben Kunden** in der Warteschlange liegt,
3. die **Anzahl der offenen Aufträge** (Größe der Warteschlange) *vor* der Annahme.

## Äquivalenzklassen

| # | Eingangsgröße | gültige ÄK (kein Ablehnungsgrund) | ungültige ÄK (Ablehnungsgrund) |
|---|---|---|---|
| A | Fahrradtyp | **ÄK1**: reparierbar = `{RACE, SINGLE_SPEED, FIXIE}` | **ÄK2**: `GRAVEL` · **ÄK3**: `EBIKE` |
| B | Kunde schon in Queue? | **ÄK4**: kein offener Auftrag desselben Kunden | **ÄK5**: bereits ein offener Auftrag desselben Kunden |
| C | Queue-Größe vor Annahme | **ÄK6**: `0 … 4` (Platz frei) | **ÄK7**: `≥ 5` (Queue voll) |

> **Annahme (`true`) ⇔ ÄK1 ∧ ÄK4 ∧ ÄK6.**
> Sobald *eine* ungültige Klasse (ÄK2, ÄK3, ÄK5 oder ÄK7) zutrifft, wird abgelehnt.

Anmerkungen:

- Typ A ist diskret (Aufzählung). Statt numerischer Grenzwerte werden **Repräsentanten** je Klasse
  getestet — insbesondere **beide** Ablehnungs­typen `GRAVEL` und `EBIKE` einzeln (sie sind zwei
  getrennte `if`-Bedingungen) sowie mindestens ein reparierbarer Typ (idealerweise alle drei).
- Bedingung (3) prüft die **Kundengleichheit**. Da pro Kunde nur ein offener Auftrag erlaubt ist,
  müssen für die Queue-Größen-Tests die bereits eingereihten Aufträge **verschiedene** Kunden haben
  (sonst greift schon ÄK5 statt ÄK7).

## Grenzwertanalyse

Nur die zählbare Größe **C (Queue-Größe)** liefert echte numerische Grenzwerte. Die Code-Bedingung
ist `size() > 4` ⇒ Ablehnung, gültig ist also `size() ≤ 4`. Die Grenze liegt zwischen **4 und 5**.

| Queue-Größe vorher | `size() > 4` | Ergebnis | Bemerkung |
|---|---|---|---|
| `0` | false | **angenommen** | unterer Grenzwert (leere Queue) |
| `3` | false | **angenommen** | knapp innerhalb |
| `4` | false | **angenommen** | **oberer gültiger Grenzwert** → danach 5 in Queue = Maximum |
| `5` | true  | **abgelehnt**  | **erster ungültiger Wert** über der Grenze (Queue voll) |

Für **B** ist die „Grenze“ 0 ↔ 1 passende(r) Auftrag/Aufträge in der Queue: `0` passende → Annahme
möglich, `≥ 1` passender → Ablehnung.

## Abgeleitete Testfälle (noch keine Implementierung!)

Notation Queue-Inhalt = Kundennamen der bereits offenen Aufträge (alle reparierbar).

| TC | Typ neu | Queue vorher (Kunden) | Größe vorher | Kunde neu | erwartet | abgedeckte ÄK / GW |
|----|---------|-----------------------|:-----------:|-----------|:--------:|--------------------|
| **TC1** | `RACE` | – (leer) | 0 | `A` | `true`  | ÄK1, ÄK4, ÄK6; GW Größe = 0 |
| **TC2a**| `SINGLE_SPEED` | – | 0 | `A` | `true`  | ÄK1 (Repräsentant) |
| **TC2b**| `FIXIE` | – | 0 | `A` | `true`  | ÄK1 (Repräsentant) |
| **TC3** | `GRAVEL` | – | 0 | `A` | `false` | ÄK2 |
| **TC4** | `EBIKE` | – | 0 | `A` | `false` | ÄK3 |
| **TC5** | `RACE` | `{A}` | 1 | `A` | `false` | ÄK5 (Kunde doppelt) |
| **TC6** | `RACE` | `{B, C}` | 2 | `A` | `true`  | ÄK4 (verschiedene Kunden) |
| **TC7** | `RACE` | `{B, C, D, E}` | 4 | `A` | `true`  | **GW Größe = 4** (oberer gültiger Grenzwert) |
| **TC8** | `RACE` | `{B, C, D, E, F}` | 5 | `A` | `false` | ÄK7 / **GW Größe = 5** (Queue voll) |
| **TC9** | `GRAVEL` | `{B, C, D, E, F}` | 5 | `A` | `false` | Kombination mehrerer Gründe (Typ wird zuerst geprüft) |

**Hinweis zum Aufbau von TC7–TC9:** Da `pendingOrders` privat ist und nur über `accept` gefüllt
werden kann (`repair` ist noch nicht implementiert), werden die „Vorher“-Zustände durch
vorherige, gültige `accept`-Aufrufe mit **verschiedenen** Kunden erzeugt. Beim 5. gültigen Aufruf
ist die Größe vorher `4` (→ TC7, angenommen, danach 5 in der Queue); ein 6. Aufruf sieht Größe `5`
(→ TC8, abgelehnt).

Die konkrete Umsetzung dieser Testfälle mit JUnit + Mockito erfolgt in Aufgabe 2.2
(`src/test/java/cyclechronicles/ShopAcceptTest.java`).
