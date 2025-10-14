# ✈️ Itinerary Prettifier

[![Java](https://img.shields.io/badge/Language-Java-blue)](https://www.java.com/)  
[![License](https://img.shields.io/badge/License-None-lightgrey)]()  

**Itinerary Prettifier** is a command-line tool that converts raw flight itineraries into customer-friendly formats. Perfect for travel agencies like *Anywhere Holidays*.

---

## 🌟 Features

- Converts **IATA (#XXX)** and **ICAO (##XXXX)** airport codes into airport or city names (`*#XXX` → city).
- Reformats ISO dates and times:
  - `D(2022-05-09T08:07Z)` -> `09 May 2022`
  - `T12(2069-04-24T19:18-02:00)` -> `07:18PM (-02:00)`
  - `T24(2032-07-17T04:08+13:00)` -> `04:08 (+13:00)`
  
- Cleans vertical whitespace (`\r`, `\f`, `\v`) and trims consecutive blank lines.
- Terminal output is **color-coded**:
  - **Green & bold** → Airport names/cities
  - **Green** → Dates
  - **Blue** → Times
  - **Cyan** → Time offsets
  - **Red** → Missing/invalid codes
- Supports dynamic CSV column ordering.

---

## 📦 Installation

Clone and compile:

```bash
git clone https://your-gitea-instance/username/itinerary-prettifier.git
cd itinerary-prettifier
javac Prettifier.java AirportUtils.java DateTimeUtils.java Colors.java Airport.java

🚀 Usage

java Prettifier ./input.txt ./output.txt ./airport-lookup.csv

Help:

java Prettifier -h

🛫 Airport Code Examples
Input	Output
#LAX	Los Angeles International Airport
##EGLL	London Heathrow Airport
*#LHR	London
⏱ Date & Time Examples
Input	Output
D(2025-10-14T12:30Z)	14 Oct 2025
T12(2025-10-14T12:30Z)	12:30PM (+00:00)
T24(2025-10-14T12:30Z)	12:30 (+00:00)
⚠️ Error Handling

    Wrong arguments → prints usage

    Missing input → Input not found

    Missing CSV → Airport lookup not found

    Malformed CSV → Airport lookup malformed

    Output file never overwritten on error

🔹 Demo (Terminal Output)

Example with colors:

Flight from Los Angeles International Airport to London Heathrow Airport on 14 Oct 2025
Departure 12:30PM (+00:00)

🗂 Workflow Diagram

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
