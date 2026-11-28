# GradePath

A Java terminal app for calculating your current grade, trying hypothetical scores, and finding the average you need on remaining work.

## The Problem

When a final is worth half the course, an 86% on completed work still leaves a lot open. GradePath uses the weights from your syllabus to answer questions like “What would an 80 on the final do to my grade?”

## How It Works

Enter each component and its share of the course until the weights total 100%. Enter scores as percentages and leave ungraded work blank. A zero counts as a completed score. GradePath prints your current weighted grade and opens a menu. You can try hypothetical scores as many times as you like and check whether a target is within reach.

![Course entry and grade calculations](GradePathFlowchart.drawio.png)

## Tech Stack

Java 17 or newer, using the standard library. Scanner reads terminal input, ArrayList holds the course components, and BigDecimal handles decimal weights and scores. Everything stays in memory during the session. Git and GitHub track the project.

## Setup and Usage

1. Install Git and a JDK, version 17 or newer. Check with `git --version` and `java --version`.
2. Open a terminal and run:

   ```sh
   git clone https://github.com/dharsurjosnato/GradePath.git
   cd GradePath
   java src/GradePath.java
   ```

3. Enter these names and weights, then enter the scores when prompted.

   | Component | Weight | Score |
   |---|---:|---|
   | Homework | 20 | 80 |
   | Midterm | 30 | 90 |
   | Final | 50 | Press Enter |

   The current grade is `86.00%`. Choose **2** and enter **80** to get a projected final grade of `83.00%`. Choose **3** and enter **90** to get a required average of `94.00%` on the remaining work. Choose **4** to exit.

## Roadmap

- [x] Enter course components and validate weights.
- [x] Record completed scores and mark ungraded work.
- [x] Calculate the current weighted grade.
- [x] Project a final grade using hypothetical scores.
- [x] Calculate the required remaining average and flag unreachable targets.
- [ ] Set custom letter-grade thresholds (Schedule feature).
- [ ] Save and load a course for a later session.

## Demo

Walkthrough link will be added after recording.

## Author

Surjosnato Dhar, Purdue University
