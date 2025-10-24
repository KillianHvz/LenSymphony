package fr.univartois.butinfo.lensymphony;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import fr.univartois.butinfo.lensymphony.musicxml.MusicXMLSaxParser;
import fr.univartois.butinfo.lensymphony.notes.AbstractNoteFactory;
import fr.univartois.butinfo.lensymphony.notes.Score;
import fr.univartois.butinfo.lensymphony.notes.Staff;
import fr.univartois.butinfo.lensymphony.notes.Instrument;
import fr.univartois.butinfo.lensymphony.notes.SimpleNoteFactory;
import fr.univartois.butinfo.lensymphony.synthesizer.CompositeMusicSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.CompositeMusicSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.MusicSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.SimpleMusicSynthesizer;
import fr.univartois.butinfo.lensymphony.musicxml.WavFileWriter;


import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

/**
 * @author Lebas Enzo
 * @version 1.0.1
 */
@Command(
        name = "lensymphony",
        description = "Synthesizes and plays music from MusicXML files",
        mixinStandardHelpOptions = true,
        version = "LenSymphony 0.3.0"
)
public final class LensSymphonyCLI implements Callable<Integer> {

    private static final AbstractNoteFactory noteFactory = SimpleNoteFactory.getInstance();

    @Option(
            names = {"-i", "--input"},
            description = "Input MusicXML file to synthesize",
            required = true
    )
    private File inputFile;

    @Option(
            names = {"-o", "--output"},
            description = "Output audio file to save the synthesized music"
    )
    private File outputFile;

    @Option(
            names = {"-p", "--play"},
            description = "Play the music in real-time"
    )
    private boolean play;

    @Option(
            names = {"-v", "--voice"},
            description = "Specify instrument for a voice (format: id:instrument)",
            paramLabel = "<id>:<instrument>"
    )
    private Map<Integer, String> voiceInstruments = new HashMap<>();

    public static void main(String[] args) {
        int exitCode = new CommandLine(new LensSymphonyCLI()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() throws Exception {
        if (!inputFile.exists()) {
            System.err.println("Error: Input file does not exist: " + inputFile);
            return 1;
        }

        if (!play && outputFile == null) {
            System.err.println("Error: You must specify at least --play or --output");
            return 1;
        }

        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser saxParser = factory.newSAXParser();

        System.out.println("Parsing MusicXML file: " + inputFile);
        MusicXMLSaxParser handler = new MusicXMLSaxParser(noteFactory);
        saxParser.parse(inputFile, handler);

        List<Instrument> instruments = buildInstrumentList(handler.getParts().size());

        Score piece = new Score(handler.getTempo());

        int instrumentIndex = 0;
        double volume = 0.8;
        for (var notes : handler.getParts().values()) {
            Instrument instrument = instruments.get(instrumentIndex % instruments.size());
            Staff staff = new Staff(instrument);
            notes.forEach(staff::addNote);
            piece.addStaff(staff);
            instrumentIndex++;
        }

        List<MusicSynthesizer> voices = new ArrayList<>();

        for (Staff staff : piece) {
            SimpleMusicSynthesizer sms = new SimpleMusicSynthesizer(
                    piece.getTempo(),
                    staff,
                    staff.getInstrument().getSynthesizer(),
                    volume
            );
            voices.add(sms);
        }

        CompositeMusicSynthesizer music = new CompositeMusicSynthesizer(voices);

        System.out.println("Synthesizing music...");
        music.synthesize();

        if (outputFile != null) {
            System.out.println("Saving to file: " + outputFile);
            saveToFile(music, outputFile);
        }

        if (play) {
            System.out.println("Playing music...");
            playMusic(music);
        }

        System.out.println("Done!");
        return 0;
    }

    private List<Instrument> buildInstrumentList(int numberOfParts) {
        List<Instrument> instruments = new ArrayList<>();

        if (voiceInstruments.isEmpty()) {
            instruments.add(Instrument.XYLOPHONE);
            instruments.add(Instrument.XYLOPHONE2);
            instruments.add(Instrument.TRIANGLE);
            instruments.add(Instrument.SNARE);
            instruments.add(Instrument.BASS_DRUM);
            instruments.add(Instrument.CYMBAL);
        } else {
            for (int i = 0; i < numberOfParts; i++) {
                if (voiceInstruments.containsKey(i)) {
                    String instrumentName = voiceInstruments.get(i);
                    try {
                        Instrument instrument = Instrument.valueOf(instrumentName.toUpperCase());
                        instruments.add(instrument);
                    } catch (IllegalArgumentException e) {
                        System.err.println("Warning: Unknown instrument '" + instrumentName
                                + "' for voice " + i + ". Using XYLOPHONE as default.");
                        instruments.add(Instrument.XYLOPHONE);
                    }
                } else {
                    instruments.add(Instrument.XYLOPHONE);
                }
            }
        }

        return instruments;
    }

    private void saveToFile(CompositeMusicSynthesizer music, File file) throws Exception {
        System.out.println("Saving music to: " + file.getAbsolutePath());
        WavFileWriter.write(file, music.getSamples());
        System.out.println("File successfully saved!");
    }

    private void playMusic(CompositeMusicSynthesizer music) throws Exception {
        music.play();
    }
}