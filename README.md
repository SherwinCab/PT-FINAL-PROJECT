# Mamang Sorbetero: Disk Scheduling Simulator

A Java (Swing) program that shows three disk scheduling algorithms, *FCFS*, *SSTF*, and *SCAN*, as an ice cream vendor walking down a street.

- The vendor is the disk head.
- House numbers are cylinders.
- Houses that call "Manong, sorbetes!" are the requests.
- The distance walked is the head movement.

## Files

- DiskScheduler.java: the algorithms
- MamangSorbeteroGUI.java: the animated GUI (main program)

## How to use

1. Enter the vendor position, first house, last house, SCAN direction, and the houses that are calling (separated by spaces or commas).
2. Click *Start selling* to watch the vendor walk.
3. Use *Watch strategy* to switch between FCFS, SSTF, and SCAN.
4. Check the *Comparison* and *Report* tabs to compare the total walk of each algorithm.

## Sample input

Vendor at 53, street 0 to 199, houses calling 98 183 37 122 14 124 65 67

| Algorithm | Total walk |
|---|---|
| FCFS | 640 |
| SSTF | 236 |
| SCAN (toward the end) | 331 |

## Sample output

Using the sample input above, the *Report* tab shows:

=== MAMANG SORBETERO REPORT ===
The vendor starts at house #53 | Street: house #0 to #199
SCAN direction: toward the end of the street
Houses calling: 98 183 37 122 14 124 65 67

FCFS (first call, first served)
  Total distance walked: 640 houses
  Route: 53 98 183 37 122 14 124 65 67

SSTF (nearest house first)
  Total distance walked: 236 houses
  Route: 53 65 67 37 14 98 122 124 183

SCAN (walk to the end of the street, then turn back)
  Total distance walked: 331 houses
  Route: 53 65 67 98 122 124 183 199 37 14

SHORTEST WALK: SSTF (236 houses)

While the vendor walks, the animation shows a live counter, and a banner appears when everyone is served:

Strategy: SCAN
Distance walked: 331 houses
Ice cream sold to: 8 / 8

All customers served!  Total walk: 331 houses

## Team

Mamang Sorbetero
ACUÑA, CHRISMAR C.
BUELA KRIZ LAWRENCE  G
CABLAO SHERWIN MARTIN P.
CABODIL MARC ADRIAN M.
