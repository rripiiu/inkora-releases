"""Summarize FrameMetrics collected by ScrollProbe, in milliseconds."""
from collections import defaultdict
from math import ceil
from pathlib import Path
import sys

def cases(path):
    results = defaultdict(list)
    active = None
    for line in Path(path).read_text(encoding="utf-8").splitlines():
        if line.startswith("SCENARIO "):
            active = line.split()[1]
        elif active and line[0:1].isdigit() and line.count(",") == 2:
            results[active].append(tuple(int(ns) / 1_000_000 for ns in line.split(",")))
    return results

def percentile(values, rank):
    return sorted(values)[max(0, ceil(rank * len(values)) - 1)]

print("run,scenario,frames,p95_ms,over_16_7_pct,draw_p95_ms,issue_p95_ms")
for path in sys.argv[1:]:
    for scenario, frames in cases(path).items():
        total, draw, issue = zip(*frames)
        print(f"{Path(path).stem},{scenario},{len(frames)},{percentile(total, .95):.2f},"
              f"{100*sum(x>16.7 for x in total)/len(frames):.1f},"
              f"{percentile(draw, .95):.2f},{percentile(issue, .95):.2f}")
