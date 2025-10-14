Itinerary Prettifier

Itinerary Prettifier is a command-line tool designed to convert raw flight itineraries into customer-friendly, readable formats. It is especially useful for travel agencies like Anywhere Holidays where administrators receive text-based flight itineraries that are not suitable for direct customer delivery.

Features

Converts IATA and ICAO airport codes into readable airport names or city names.

Reformats dates and times into customer-friendly formats.

Dates: D(2007-04-05T12:30−02:00) → 05 Apr 2007

12-hour times: T12(2007-04-05T12:30−02:00) → 12:30PM (-02:00)

24-hour times: T24(2007-04-05T12:30−02:00) → 12:30 (-02:00)

Handles vertical whitespace characters (\r, \f, \v) and normalizes them into new lines.

Cleans consecutive blank lines (max two) and trims trailing whitespace.

Error handling for missing files, malformed data, or incorrect arguments.

Supports dynamic column ordering in the airport lookup CSV.

Optional color-coded output for improved readability in the terminal.

Installation

Compile the project using javac: