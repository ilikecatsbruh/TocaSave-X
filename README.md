# TocaSave X

A Greek-language Android save-file inspection toolkit with an icy cyan, Apple-inspired Liquid Glass interface.

## Current status

Initial UI and build foundation (v0.1.0). This first version contains the visual home screen and an Android APK workflow. Save import, JSON editing, validation, and backup/restore are the next implementation steps.

## Build

Run: gradle assembleDebug

APK output: app/build/outputs/apk/debug/app-debug.apk

## Safety

TocaSave X works with save files the user explicitly imports through Android's document picker. It does not bypass paid content, purchases, or payment verification. Supported fields will only be exposed after the actual save format has been inspected.

## Interface

- Greek UI
- Cyan / ice-blue Liquid Glass styling
- Easy Mod and Expert Mode entry points
- Backup workflow entry point
