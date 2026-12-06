#!/bin/sh
set -eu
mkdir -p out
javac -d out src/main/java/com/yubi/bond/*.java
java -cp out com.yubi.bond.Main --sample
