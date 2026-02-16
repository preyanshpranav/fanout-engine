package com.fanout.ingestion;

import com.fanout.model.Record;
import com.univocity.parsers.csv.CsvParser;
import com.univocity.parsers.csv.CsvParserSettings;

import java.io.FileReader;
import java.io.IOException;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class CsvRecordReader implements AutoCloseable {
    private final CsvParser parser;
    private final FileReader reader;

    public CsvRecordReader(String filePath) throws IOException {
        CsvParserSettings settings = new CsvParserSettings();
        settings.setHeaderExtractionEnabled(true);
        parser = new CsvParser(settings);
        reader = new FileReader(filePath);
        parser.beginParsing(reader);
        parser.parseNext();  // skip header
    }

    public Stream<Record> streamRecords() {
        return StreamSupport.stream(
                () -> parser.iterateRecords(reader).spliterator(), false)
                .map(row -> new Record(
                        row.getString("id"),
                        row.getString("name"),
                        row.getString("email"),
                        row.getInt("age")
                ));
    }

    @Override
    public void close() throws IOException {
        parser.stopParsing();
        reader.close();
    }
}