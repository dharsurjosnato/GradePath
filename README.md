# GradePath

GradePath is a Java program that calculates your current grade and what you need on the remaining work to reach a target grade.

## The Problem

I wanted a way to answer questions like “What do I need on the final to get a 90 in this class?” Each class uses different weights, so I wanted to be able to enter the numbers from my syllabus and try a few scores.

## How It Works

Enter the parts of your course and how much each one is worth. Once the weights add up to 100%, enter the scores you have so far. If something hasn't been graded, press Enter to leave it blank. If you earned a zero, type 0.

The program shows your current grade. You can then use the menu to try a hypothetical score or find out what average you need on the remaining work.

Choose option 5 to enter the letter-grade cutoffs from your syllabus. For example, if a B starts at 83%, enter B and then 83. Press Enter at the next letter prompt to save your cutoffs and return to the menu. Options 1 and 2 then show a letter next to your current or projected grade.

![GradePath flowchart showing the grade calculations and custom letter-grade cutoffs](GradePathFlowchart.drawio.png)

## Tech Stack

I used Java and its standard library. The program runs in the terminal and keeps the course information in memory until you exit. I used Git and GitHub for version control. I also used Bash to run automated tests for the grade calculations and letter-grade cutoffs.

## How to Run It

Install Git and a Java JDK (version 17 or newer). Then open a terminal and run these commands:

```
git clone https://github.com/dharsurjosnato/GradePath.git
cd GradePath
java src/GradePath.java
```

To run the tests, enter `bash tests/test-grades.sh` from the GradePath folder.

## Example

Enter Homework with a weight of 20, Midterm with a weight of 30, and Final with a weight of 50. When asked for scores, enter 80 for Homework, 90 for Midterm, and leave Final blank.

GradePath prints `Current grade: 86.00%`. Choose option 2 and try an 80 on the final. The projected grade is 83.00%. Choose option 3 and enter 90 as your target. The program tells you that you need 94.00% on the final.

## Roadmap

- [x] Enter course components and check that their weights add up to 100%.
- [x] Record scores and leave ungraded work blank.
- [x] Calculate the current grade.
- [x] Try hypothetical scores.
- [x] Calculate what is needed for a target grade.
- [x] Add custom letter-grade cutoffs.
- [ ] Save a course so it can be opened again later.

## Demo

I'll add the walkthrough link here after recording it.
