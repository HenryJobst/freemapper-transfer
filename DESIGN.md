---
name: freemapper-transfer
description: The suite's wayfinding signs on Android; Material 3 for structure and controls.
colors:
  ground: "#f2f5f8"
  surface: "#ffffff"
  ink: "#14202b"
  rule: "#d5dbe1"
  bar: "#e4e9ee"
  orange: "#f26a1b"
  slate-label: "#51606d"
  field-edge: "#7a8896"
  signal-red: "#b3261e"
  info-tile: "#1f78c1"
---

# Design System: freemapper-transfer

Material 3 (Material Components for Views) decides structure, navigation, controls, type scale and motion. The suite
gives the colours, the pictograms and small radii. No Dynamic Color: the suite looks the same on every tablet.

- **Colours** are Material roles in `values/colors.xml` and `values-night/colors.xml`, taken from freemapper-print. Layouts
  use roles, never hex.
- **One orange:** filled orange with ink text marks the one primary action of a screen, nothing else.
- **Head:** an ink top app bar that runs behind the status bar.
- **Status** always has a pictogram and words, never colour alone. Pictograms are rounded squares on a 24 grid with
  cut-out glyphs.
- **Flat:** rows and rules, no cards in cards, no shadows on panes. Corner radius 4 dp, dialogs 8 dp.
- **Type:** the system face in Material roles, sp only.
- **Width:** content is at most 560 dp wide and centred on a tablet. Buttons are 56 dp high.
- **Check** every screen in the emulator: tablet and phone, light and dark, font scale 1.3, German and English.
