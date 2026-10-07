#!/usr/bin/env bash
set -e
rm -rf out sources.txt
mkdir -p out
find src -name '*.java' > sources.txt
javac -encoding UTF-8 -d out @sources.txt
rm sources.txt
java -cp out supermarket.App
