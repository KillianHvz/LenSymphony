/**
 * LenSymphony - A simple music synthesizer library developed in Lens, France.
 * Copyright (c) 2025 Romain Wallon - Université d'Artois.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to
 * deal in the Software without restriction, including without limitation the
 * rights to use, copy, modify, merge, publish, distribute, sublicense, and/or
 * sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR
 * OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE
 * USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package fr.univartois.butinfo.lensymphony;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import fr.univartois.butinfo.lensymphony.musicxml.MusicXMLSaxParser;
import fr.univartois.butinfo.lensymphony.notes.*;
import fr.univartois.butinfo.lensymphony.notes.Score;
import fr.univartois.butinfo.lensymphony.synthesizer.CompositeMusicSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.MusicSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.SimpleMusicSynthesizer;

/**
 * The LenSymphony class provides a simple application to synthesize and play music from a
 * MusicXML file.
 * This file must be provided as a command line argument to the application.
 *
 * @author Romain Wallon
 *
 * @version 0.2.0
 */
public final class LenSymphony {

    /**
     * The note factory used to create {@link Note} instances.
     */
    private static AbstractNoteFactory noteFactory = SimpleNoteFactory.getInstance();

    /**
     * Private constructor to prevent instantiation.
     */
    private LenSymphony() {
        throw new AssertionError("No LenSymphony instances for you!");
    }

    /**
     * The main entry point of the LenSymphony application.
     *
     * @param args The command-line arguments. The first argument must be the path
     *             to the MusicXML file to play.
     *             Example: {@code java LenSymphony src/main/resources/mystere-3.xml}
     *
     * @throws Exception If any parsing, synthesis, or playback error occurs.
     */
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            throw new IllegalArgumentException("MusicXML file is required as single argument");
        }

        // Parsing the MusicXML file
        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser saxParser = factory.newSAXParser();
        MusicXMLSaxParser handler = new MusicXMLSaxParser(noteFactory);
        saxParser.parse(new File(args[0]), handler);

        // Building the musical score
        Score piece = new Score(handler.getTempo());
        Map<String, List<Note>> parts = handler.getParts();

        // List of synthesizers (one per voice)
        List<MusicSynthesizer> voices = new ArrayList<>();

        Instrument[] selectedInstruments = {
                Instrument.XYLOPHONE,
                Instrument.XYLOPHONE2,
                Instrument.TRIANGLE,
                Instrument.SNARE,
                Instrument.BASS_DRUM,
                Instrument.CYMBAL
        };

        int index = 0;
        double volume = 0.8;


        for (var notes : parts.values()) {
            // Assign a different instrument to each voice
            Instrument instrument = selectedInstruments[index % selectedInstruments.length];
            index++;

            Staff staff = new Staff(instrument);
            notes.forEach(staff::addNote);
            piece.addStaff(staff);

            // Create a simple synthesizer for this voice
            SimpleMusicSynthesizer sms = new SimpleMusicSynthesizer(
                    piece.getTempo(),
                    staff,
                    instrument.getSynthesizer(),
                    volume
            );
            voices.add(sms);
        }

        CompositeMusicSynthesizer music = new CompositeMusicSynthesizer(voices);

        music.synthesize();
        music.play();
    }
}