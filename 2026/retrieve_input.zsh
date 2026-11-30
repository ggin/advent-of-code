#!/bin/zsh
# Usage: AOC_SESSION=<session cookie value> ./retrieve_input.zsh <day>
year=2026
day=$1
: "${day:?usage: ./retrieve_input.zsh <day>}"
: "${AOC_SESSION:?set AOC_SESSION to your adventofcode.com session cookie}"
curl --fail -b "session=$AOC_SESSION" "https://adventofcode.com/$year/day/$day/input" > "src/main/resources/day$day-input.txt"
