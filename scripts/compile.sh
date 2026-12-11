#!/bin/sh
export CLASSPATH=$CLASSPATH:$PWD/src/pg73jdbc3.jar
javac src/ProjectExplorer.java && \
java -cp "src:$PWD/src/pg73jdbc3.jar" ProjectExplorer $USER"_Project_DB" $PGPORT $USER
