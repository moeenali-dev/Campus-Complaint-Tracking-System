# Campus Complaint Tracking System

A role-based Java Swing desktop application with File I/O for managing university complaints from submission to resolution.

## Features
- 5 roles (Student, Professor, Staff, Resolver, Manager) with tailored Swing dashboards
- 5 complaint categories with urgency + issue-weight priority deadlines (7 days down to 1 hour)
- Sequential progress updates (25% -> 50% -> 75% -> 100%)
- Workload-based resolver auto-assignment, flagging, queries, and 48-hour reassignments
- 0-100% feedback ratings and notifications persisted to data/notifications.txt

## Project Structure
- src/com/campuscomplaint/ - exception, model, service, ui, util, Main.java
- data/ - users.txt, complaints.txt, notifications.txt
- resources/images/ - app logo
- screenshots/ - UI walkthrough captures
- run.bat - Windows launcher

## Run
Double-click run.bat on Windows, or compile manually:

cd src
javac -d . com/campuscomplaint/Main.java com/campuscomplaint/model/*.java com/campuscomplaint/service/*.java com/campuscomplaint/ui/*.java com/campuscomplaint/exception/*.java com/campuscomplaint/util/*.java
java com.campuscomplaint.Main

## Demo Accounts
- Manager: MGR-01 / admin123
- Resolvers: RES-IT, RES-ACAD, RES-ADMIN, RES-INFRA, RES-LIB, RES-GEN / respass
- Complainants: STU-001, PROF-001, STF-001 / pass123

## Team & Course
Moeen Ali Abdullah Awan (FA25-BCS-058) & Mohammad Ali Mughal (FA25-BCS-059) - CSC241 OOP, COMSATS University Islamabad (Spring 2026).
