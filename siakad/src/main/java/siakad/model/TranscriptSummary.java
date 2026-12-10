package siakad.model;

import java.util.List;

public record TranscriptSummary(List<TranscriptEntry> entries, double semesterIndex, double cumulativeIndex) { }
