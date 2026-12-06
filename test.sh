#!/bin/sh
set -eu
mkdir -p out
javac -d out src/main/java/com/yubi/bond/*.java tests/com/yubi/bond/*.java
java -cp out com.yubi.bond.BondPricerTest
