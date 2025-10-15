# ✈️ Itinerary Prettifier

[![Java](https://img.shields.io/badge/Language-Java-blue)](https://www.java.com/)  
[![License](https://img.shields.io/badge/License-None-lightgrey)]()  

**Itinerary Prettifier** is a command-line tool that converts raw flight itineraries into customer-friendly formats. Perfect for travel agencies like *Anywhere Holidays*.

---

## 🌟 Features

- Converts **IATA (#XXX)** and **ICAO (##XXXX)** airport codes into airport or city names (`*#XXX` → city).
- Reformats ISO dates and times:
  - `D(2022-05-09T08:07Z)` → `09 May 2022`
  - `T12(2069-04-24T19:18-02:00)` → `07:18PM (-02:00)`
  - `T24(2032-07-17T04:08+13:00)` → `04:08 (+13:00)`

- Cleans vertical whitespace (`\r`, `\f`, `\v`) and trims consecutive blank lines.
- Terminal output is **color-coded**:
  - **Green & bold** → Airport names/cities
  - **Green** → Dates
  - **Blue** → Times
  - **Cyan** → Time offsets
  - **Red** → Missing/invalid codes
- Supports dynamic CSV column ordering.
- **Dynamic CSV Column Support**  
  The airport lookup CSV can have columns in any order.
---

## 🚀 Usage

`java Prettifier ./input.txt ./output.txt ./airport-lookup.csv`

Help:

`java Prettifier -h`

## 🛫 Airport Code Examples

`#LAX`     → `Los Angeles International Airport`  
`##EGLL`   → `London Heathrow Airport`  
`*#LHR`    → `London`  

## ⏱ Date & Time Examples

`D(2022-05-09T08:07Z)` → `09 May 2022`  
`T12(2069-04-24T19:18-02:00)` → `07:18PM (-02:00)`  
`T24(2032-07-17T04:08+13:00)` → `04:08 (+13:00)`  


## ⚠️ Error Handling

`Wrong arguments` → `prints usage`  
`Missing input` → `Input not found` 
`Missing CSV`  → `Airport lookup not found`  
`Malformed CSV`  → ` Airport lookup malformed`  
`Output file never overwritten on error`  

## 📄 Input File Examples

Your flight departs from #HAJ, and your destination is ##EDDW.
Flight booked: #LAX to *#TLL
Departure: D(2023-09-18T15:30-07:00)
Time: T12(2023-09-18T15:30-07:00)

## 📄 Output File Examples

Your flight departs from Hannover Airport, and your destination is Bremen Airport.
Flight booked: Los Angeles International Airport to Tallinn
Departure: 18 Sep 2023
Time: 03:30PM (-07:00)


In terminal, airport names will appear green & bold, dates in blue, and times in blue.
## 🗂 Workflow Diagram

<pre>
Input File (.txt)
       │
       ▼
  Prettifier CLI
       │
       ├─ Replace airport codes (# / ## / *#)
       ├─ Format dates & times (D / T12 / T24)
       ├─ Clean whitespace & blank lines
       └─ Colorize output for terminal
       │
       ▼
  Output File (.txt)
<pre>