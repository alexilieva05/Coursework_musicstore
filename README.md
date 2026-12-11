Music Store Manager

Course project for Programming Principles (UNWE).

Name: Alexandra Ilieva, student ID 24180141, group 1364

A Java Swing desktop application that connects to a Microsoft SQL Server database through JDBC and manages a table of songs and their inventory.

Features Show all records (SELECT): the songs table is displayed in a sortable table when the app starts and can be reloaded from the menu or the view button. Add song record (INSERT): a form for entering a new record (ID, Album, Artist, Price, Year). Delete selected record (DELETE): deletes the row selected in the table. Menu bar with File and Data menus for the options above. Input and database errors are shown in a text area at the bottom of the window.

The script musicstore.sql creates the table and adds sample rows.

How to run

1-In SQL Server Management Studio, select your database and run musicstore.sql.

2-Open MusicStore.java and set the connectionUrl field to your own server, database name, user and password.
