#!/bin/bash
echo "creating db named ... "$USER"_Project_DB"
cs166_createdb $USER'_Project_DB'
cs166_psql $USER'_Project_DB' < sql/create_tables.sql
cs166_psql "$USER"_Project_DB < sql/sample_data.sql
cs166_db_status
