#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."

# Homework is 80/100, Midterm is 90/100, and the Final is ungraded.
course='Homework\n20\nMidterm\n30\nFinal\n50\n80\n90\n\n'

expect_line() {
    if ! grep -Fxq "$1" <<< "$output"; then
        echo "FAIL: expected '$1'"
        echo "$output"
        exit 1
    fi
}

output=$(printf '%b' "${course}2\n80\n3\n90\n4\n" | java src/GradePath.java)
expect_line 'Current grade: 86.00%'
expect_line 'Projected final grade: 83.00%'
expect_line 'Required average on remaining work: 94.00%'
echo "PASS: original grade calculations"

# A projection exactly at the B cutoff should earn a B.
output=$(printf '%b' "${course}5\nB\n83\nA\n90\n\n1\n2\n80\n4\n" | java src/GradePath.java)
expect_line 'Current grade: 86.00% (B)'
expect_line 'Projected final grade: 83.00% (B)'
echo "PASS: custom letter cutoffs"
