package cz.school.productmerge.model;

public record SourceRecord<T>(int index, String fileName, T payload) {
}
