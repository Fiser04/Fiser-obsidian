package cz.school.productmerge.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties(prefix = "app.data")
public class DataProperties {

    private String skladDir = "data/input/sklad";
    private String vydejnaDir = "data/input/vydejna";
    private String outputFile = "data/output/export.json";

    public String getSkladDir() {
        return skladDir;
    }

    public void setSkladDir(String skladDir) {
        this.skladDir = skladDir;
    }

    public String getVydejnaDir() {
        return vydejnaDir;
    }

    public void setVydejnaDir(String vydejnaDir) {
        this.vydejnaDir = vydejnaDir;
    }

    public String getOutputFile() {
        return outputFile;
    }

    public void setOutputFile(String outputFile) {
        this.outputFile = outputFile;
    }

    public Path getSkladPath() {
        return Path.of(skladDir);
    }

    public Path getVydejnaPath() {
        return Path.of(vydejnaDir);
    }

    public Path getOutputPath() {
        return Path.of(outputFile);
    }
}
