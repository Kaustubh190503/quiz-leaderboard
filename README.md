# Quiz Leaderboard System

## Overview

This project implements a leaderboard system by consuming API responses, handling duplicate data, and computing final scores.

## Features

* Polls API 10 times
* Handles duplicate entries using (roundId + participant)
* Aggregates scores
* Sorts leaderboard
* Submits final result

## API Note

The API occasionally returned:
`no available server`

To handle this:

* Added validation checks
* Skipped invalid responses
* Prevented crashes

## Mock Testing

Used sample data to verify:

* Deduplication
* Aggregation
* Sorting

##  How to Run

```bash
mvn clean compile
mvn exec:java
```
