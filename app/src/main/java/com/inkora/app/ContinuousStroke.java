package com.inkora.app;

import java.util.ArrayList;

/** Split a pen path at sheet edges, with a matching sample on both sides of each seam. */
final class ContinuousStroke {
    static final class Part {
        final int page;
        final Notebook.Stroke stroke;
        final double start;
        double end;

        Part(int page, Notebook.Stroke source, double start) {
            this.page = page;
            this.start = start;
            stroke = source.emptyCopy();
            stroke.shape=source.shape;
        }
    }

    /** The same batch is used for commit, undo and redo. Each member owns a stable page list. */
    static final class Edit {
        final ArrayList<Notebook.Stroke> page;
        final Notebook.Stroke stroke;
        final int index;

        Edit(ArrayList<Notebook.Stroke> page, Notebook.Stroke stroke, int index) {
            this.page = page;
            this.stroke = stroke;
            this.index = index;
        }

        void apply(Notebook book, boolean remove) {
            boolean present = false;
            for (ArrayList<Notebook.Stroke> candidate : book.pages) {
                if (candidate == page) { present = true; break; }
            }
            if (!present) return;
            if (remove) page.remove(stroke);
            else if (!page.contains(stroke)) page.add(Math.min(index, page.size()), stroke);
            book.invalidateSnapshot(page);
        }
    }

    static ArrayList<Edit> append(Notebook book, ArrayList<Part> parts) {
        ArrayList<Edit> edits = new ArrayList<>();
        for (Part part : parts) {
            ArrayList<Notebook.Stroke> page = book.pages.get(part.page);
            edits.add(new Edit(page, part.stroke, page.size()));
            page.add(part.stroke);
            book.invalidateSnapshot(page);
        }
        return edits;
    }

    static void apply(Notebook book, Iterable<Edit> edits, boolean remove) {
        for (Edit edit : edits) edit.apply(book, remove);
    }

    static int firstTouched(int anchor,int count,float extent,float a,float b,float radius){
        return sheet(Math.min(a,b)-radius,anchor,count,extent);
    }
    static int lastTouched(int anchor,int count,float extent,float a,float b,float radius){
        return sheet(Math.max(a,b)+radius,anchor,count,extent);
    }

    static ArrayList<Part> split(Notebook.Stroke source, int anchor, int pageCount,
                                 float extent, boolean horizontal) {
        ArrayList<Part> result = new ArrayList<>();
        if (source.points.isEmpty()) return result;
        Notebook.Sample previous = source.points.get(0);
        int page = sheet(axis(previous, horizontal), anchor, pageCount, extent);
        Part part = new Part(page, source, 0);
        append(part, previous, anchor, extent, horizontal);
        for (int i = 1; i < source.points.size(); i++) {
            Notebook.Sample next = source.points.get(i);
            double from = axis(previous, horizontal), to = axis(next, horizontal);
            int destination = sheet(to, anchor, pageCount, extent);
            if (destination > page && to == (destination - anchor) * (double) extent)
                destination--;
            while (page != destination) {
                int direction = destination > page ? 1 : -1;
                double seam = (page - anchor + (direction > 0 ? 1 : 0)) * (double) extent;
                double fraction = to == from ? 0 : (seam - from) / (to - from);
                Notebook.Sample boundary = intersection(previous, next, fraction, seam, horizontal);
                append(part, boundary, anchor, extent, horizontal);
                part.end = i - 1 + fraction;
                if (part.stroke.points.size() > 1) result.add(part);
                page += direction;
                part = new Part(page, source, i - 1 + fraction);
                append(part, boundary, anchor, extent, horizontal);
            }
            append(part, next, anchor, extent, horizontal);
            part.end = i;
            previous = next;
        }
        if (part.stroke.points.size() > 1 || result.isEmpty()) result.add(part);
        int last = source.points.size() - 1;
        if (last > 0) {
            for (Part slice : result) {
                slice.stroke.phaseStart = source.phase((float) (slice.start / last));
                slice.stroke.phaseEnd = source.phase((float) (slice.end / last));
            }
        }
        return result;
    }

    private static float axis(Notebook.Sample sample, boolean horizontal) {
        return horizontal ? sample.x : sample.y;
    }

    private static int sheet(double position, int anchor, int count, float extent) {
        return Math.max(0, Math.min(count - 1, anchor + (int) Math.floor(position / extent)));
    }

    private static Notebook.Sample intersection(Notebook.Sample a, Notebook.Sample b,
                                                 double fraction, double seam, boolean horizontal) {
        float x = horizontal ? (float) seam : (float) (a.x + (b.x - a.x) * fraction);
        float y = horizontal ? (float) (a.y + (b.y - a.y) * fraction) : (float) seam;
        float pressure = (float) (a.pressure + (b.pressure - a.pressure) * fraction);
        return new Notebook.Sample(x, y, pressure, a.time + Math.round((b.time - a.time) * fraction));
    }

    private static void append(Part part, Notebook.Sample sample, int anchor, float extent,
                               boolean horizontal) {
        float offset = (part.page - anchor) * extent;
        float x = horizontal ? sample.x - offset : sample.x;
        float y = horizontal ? sample.y : sample.y - offset;
        ArrayList<Notebook.Sample> points = part.stroke.points;
        if (!points.isEmpty()) {
            Notebook.Sample last = points.get(points.size() - 1);
            if (last.x == x && last.y == y) return;
        }
        points.add(new Notebook.Sample(x, y, sample.pressure, sample.time));
    }
}
