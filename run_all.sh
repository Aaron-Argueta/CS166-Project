#!/bin/bash
shopt -s expand_aliases
source ~/.bashrc 2>/dev/null

DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$DIR"

source ./scripts/startPostgreSQL.sh
source ./scripts/createPostgreDB.sh
source ./scripts/compile.sh
cs166_psql "$USER"_Project_DB < ./sql/part_e.sql
source ./scripts/stopPostgreDB.sh