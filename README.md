# LenSymphony - A simple music synthesizer library developed in Lens

This project provides a *Java* library for representing and synthesizing
musical pieces.
It allows users to define musical notes, silences, and staffs, and to
synthesize the sound of a complete musical piece using virtual instruments.

## Overview

This library is composed of the following classes:

```plantuml
@startuml
hide empty members
skinparam classAttributeIconSize 0

' -------------------- '
' Note representations '
' -------------------- '

enum NoteValue {
    + {static} WHOLE
    + {static} HALF
    + {static} QUARTER
    + {static} EIGHTH
    + {static} SIXTEENTH
    + {static} THIRTY_SECOND
    + {static} SIXTY_FOURTH
    + {static} ONE_HUNDRED_TWENTY_EIGHTH
    + {static} TWO_HUNDRED_FIFTY_SIXTH
    - fractionOfWhole
    - type

    ~ NoteValue(fractionOfWhole: double, type: String)
    + duration(tempo: int): int
    + {static} fromString(type: String): NoteValue
}

enum PitchClass {
    + {static} C
    + {static} C_SHARP_D_FLAT
    + {static} D
    + {static} D_SHARP_E_FLAT
    + {static} E
    + {static} F
    + {static} F_SHARP_G_FLAT
    + {static} G
    + {static} G_SHARP_A_FLAT
    + {static} A
    + {static} A_SHARP_B_FLAT
    + {static} B

    + {static} fromName(name: String): PitchClass
}

class NotePitch {
    - {static} NB_OCTAVES: int
    - {static} NOTE_PITCHES: Map<PitchClass, NotePitch[]>
    - pitchClass: PitchClass
    - octave: int
    - frequency: double

    - NotePitch(pitchClass: PitchClass, octave: int, frequency: double)
    + {static} of(pitchClass: PitchClass, octave: int): NotePitch
    + {static} of(pitchClass: PitchClass, octave: int, alteration: int): NotePitch
    + alter(alteration: int): NotePitch
    + flat(): NotePitch
    + sharp(): NotePitch
    + frequency(): double
}

interface Note {
    + {abstract} getFrequency(): double
    + {abstract} getDuration(tempo: int): int
}

interface AbstractNoteFactory {
    + {abstract} createRest(value: NoteValue): Note
    + {abstract} createNote(pitch: NotePitch, value: NoteValue): Note
    + {abstract} createDottedNote(note: Note): Note
    + {abstract} createFermataOn(note: Note): Note
    + {abstract} createTiedNotes(notes: Note[]): Note
    + {abstract} createTiedNotes(notes: List<Note>): Note
}

NotePitch o-- PitchClass
AbstractNoteFactory --> Note : << creates >>

class RestNote implements Note {
    - value : NoteValue

    + RestNote(value : NoteValue)
    + getFrequency() : double
    + getDuration(tempo : int): int
}

RestNote ..|> Note
RestNote --> NoteValue : use

class MusicalNote implements Note {
    - pitch : NotePitch
    - value : NoteValue

    + MusicalNote(pitch : NotePitch, value : NoteValue)
    + getPitch() : NotePitch
    + getValue() : NoteValue
    + getFrequency() : double
    + getDuration(tempo : int) : int
    + toString() : String
}

MusicalNote ..|> Note
MusicalNote --> NotePitch : utilise
MusicalNote --> NoteValue : utilise

class SimpleNoteFactory implements AbstractNoteFactory {
    - {static} instance : SimpleNoteFactory

    - SimpleNoteFactory()
    + {static} getInstance : SimpleNoteFactory
    + createNote(pitch : NotePitch, value : NoteValue) : Note
    + createRest(value : NoteValue) : Note
    + createDottedNote(note : Note): Note
    + createFermataOn(note : Note): Note
    + createTiedNotes(notes : List<Note>): Note
}

SimpleNoteFactory ..|> AbstractNoteFactory
SimpleNoteFactory --> Note : crée
SimpleNoteFactory --> NotePitch : utilise
SimpleNoteFactory --> NoteValue : utilise
SimpleNoteFactory --> MusicalNote : crée
SimpleNoteFactory --> RestNote : crée

class TiedNote implements Note {
    - notes : List<Note>

    + TiedNote(List<Note> notes)
    + getFrequency() : double
    + getDuration(int tempo) : int
}

TiedNote ..|> Note

class Staff {
    - instrument : Instrument
    - notes : List<Note>

    + Staff(instrument : Instrument)
    + addNote(note : Note) : void
    + getInstrument() : Instrument
    + iterator() : Iterator<Note>
}

Staff ..|> Iterable
Staff --> Instrument
Staff *-- Note

enum Instrument {
    - synthesizer : NoteSynthesizer

    + PIANO
    + ORGAN
    + VIOLIN
    + GUITAR
    + PIANO
    + FLUTE
    + TAMTAM
    + MARACAS
    + Instrument(synthesizer : NoteSynthesizer)
    + getSynthesizer() : NoteSynthesizer
}

Instrument --> NoteSynthesizer

class Fermata implements Note {
    - note : Note

    + Fermata(note : Note)
    + getFrequency() : double
    + getDuration() : int
}
Fermata ..|> Note

' NEW: Dotted Note Decorator '
class DottedNote implements Note {
    - decoratedNote : Note

    + DottedNote(decoratedNote : Note)
    + getFrequency() : double
    + getDuration(tempo : int) : int
}
DottedNote ..|> Note
DottedNote --> Note : << decorates >>



' ------- '
' Parsing '
' ------- '

class MusicXMLSaxParser {
    + MusicXMLSaxParser(noteFactory: AbstractNoteFactory)
    + getTempo(): int
    + getParts(): Map<String,List<Note>>
    + getNotes(partId: String): List<Note>
}

MusicXMLSaxParser --> AbstractNoteFactory : << uses >>

' --------------- '
' Sound synthesis '
' --------------- '

interface NoteSynthesizer {
    + {static} SAMPLE_RATE: int
    + {abstract} synthesize(note: Note, tempo: int, volume: double): double[]
}

abstract class AbstractNoteSynthesizer implements NoteSynthesizer {
    # baseSynth : NoteSynthesizer

    # AbstractNoteSynthesizer(baseSynth : NoteSynthesizer)
    + synthesize(note : Note, tempo : int, volume : double)
}

class PureNoteSynthesizer implements NoteSynthesizer {
    - {static} instance : PureNoteSynthesizer
    
    - PureNoteSynthesizer()
    + {static} getInstance() : PureNoteSynthesizer
    + synthesize(note: Note, tempo: int, volume: double): double[]
}

PureNoteSynthesizer --> NoteSynthesizer : use


class HarmonicNoteSynthesizer extends AbstractNoteSynthesizer {
    - harmonicsCount : int
    
    + HarmonicNoteSynthesizer(baseSynth : NoteSynthesizer, harmonicsCount : int)
    + synthesize(note : Note, tempo : int, volume : double) : double[]
}
HarmonicNoteSynthesizer --> NoteSynthesizer : << decorates >>


class ADSRNoteSynthesizer extends AbstractNoteSynthesizer {
    - attack : double
    - decay : double
    - sustain : double
    - release : double

    + ADSRNoteSynthesizer(baseSynth : NoteSynthesizer, attack : double, decay : double, sustain : double, release : double)
    + synthesize(note : Note, tempo : int, volume : double) : double[]
}
ADSRNoteSynthesizer --> NoteSynthesizer : << decorates >>

interface MusicSynthesizer {
    + {abstract} synthesize(): void
    + {abstract} getSamples(): double[]
    + {abstract} getAudioData(): byte[]
    + {abstract} play(): void
    + {abstract} save(filename: String): void
}

class SimpleMusicSynthesizer implements MusicSynthesizer {
    - {static} DEFAULT_VOLUME: double
    - notes: Iterable<Note>
    - synthesizer: NoteSynthesizer
    - tempo: int
    - samples: double[]

    + SimpleMusicSynthesizer(tempo: int, notes: Iterable<Note>, synthetizer: NoteSynthesizer)
    + synthesize(): void
    + getSamples(): double[]
}

SimpleMusicSynthesizer o-- "*" Note
SimpleMusicSynthesizer o-- "1" NoteSynthesizer

class CompositeMusicSynthesizer implements MusicSynthesizer {
    - synthesizers : List<MusicSynthesizer>
    - mixedSamples : double[]

    + CompositeMusicSynthesizer(synthesizers : List<MusicSynthesizer>)
    + synthesize() : void
    + getSamples() : double[]
    + getSynthesizerCount() : int
}

class NoiseSynthesizer extends AbstractNoteSynthesizer {
    - intensity : double
    - random : Random

    + NoiseSynthesizer(intensity : double , baseSynth : NoteSynthesizer)
    + synthesize(note : Note, tempo : int, volume : double)
}

class VibratoSynthesizer extends AbstractNoteSynthesizer {
    - depth : double
    - speed : double

    + VibratoSynthesizer(depth : double, speed : double, baseSynth : NoteSynthesizer)
    + synthesize(note : Note, tempo : int, volume : double)
}

VibratoSynthesizer --> AbstractNoteSynthesizer
NoiseSynthesizer --> AbstractNoteSynthesizer

CompositeMusicSynthesizer ..|> MusicSynthesizer

class HarmonicNoteSynthesizer extends AbstractNoteFactory {
    - harmonicsCount : int
    - hFunction : IntUnaryOperator
    - aFunction : BiFunction<int,double,double>

    + HarmonicsComplex(baseSynth : NoteSynthesizer, harmonicsCount : int, hFunction : IntUnaryOperator, aFunction : BiFunction<int,double,double>)
    + HarmonicsComplex(baseSynth : NoteSynthesizer, harmonicsCount : int)
    + synthesize(note : Note, tempo: int, volume : double)

}

HarmonicsComplex --> AbstractNoteFactory

class CymbaleSynthesizer implements NoteSynthesizer {
    - attackTime : double
    - decayTime : double
    - random : Random

    + CymbaleSynthesizer()
    + calculateEnvelope(t : double) : double
    + synthesize(note : Note, tempo: int, volume : double) : double[]
}

CymbaleSynthesizer ..|> NoteSynthesizer

class SnareDrumSynthesizer implements NoteSynthesizer {
    - attackTime : double
    - random : Random

    + SnareDrumSynthesizer()
    + calculateEnvelope(t : double)
    + synthesize(note : Note, tempo: int, volume : double) : double[]
}
SnareDrumSynthesizer ..|> NoteSynthesizer

class TriangleSynthesizer implements NoteSynthesizer{
    - {static} INSTANCE : TriangleSynthesizer

    + {static} getInstance() : TriangleSynthesizer
    - TriangleSynthesizer()
    + synthesize(note : Note, tempo : int, volume : double) : double[]

}
TriangleSynthesizer ..|> NoteSynthesizer

class XylophoneSynthesizer implements NoteSynthesizer{
    - {static} INSTANCE : XylophoneSynthesizer

    + {static} getInstance() : XylophoneSynthesizer
    - XylophoneSynthesizer
    + synthesize(note : Note, tempo : int, volume : double) : double[]
}
XylophoneSynthesizer ..|> NoteSynthesizer



' ------------ '
' Main classes '
' ------------ '

class LenSymphony {
    - {static} noteFactory: AbstractNoteFactory
    + {static} main(args: String[]): void
}

LenSymphony --> AbstractNoteFactory : << uses >>
LenSymphony --> MusicXMLSaxParser : << uses >>
LenSymphony --> MusicSynthesizer : << uses >>
LenSymphony --> Score : << uses >>
LenSymphony --> Staff : << uses >>

@enduml

```

## Feature list

| Features                                               | Design Pattern(s) (?)       | Author(s) |
|--------------------------------------------------------|-----------------------------|-----------|
| Representation of a note's pitch (name + octave)       |                             |          |
| Representation of a note/silence value                 |                             |         |
| -Representation of a musical note                       |                             |     Killian      |
| -Representation of a silence                            |                             |     Enzo      |
| Representation of a point on a note                    |                             |        Killian   |
| Representation of a tie between notes                  |                 Singleton            |      Léo     |
| Representation of a staff                              |                    Iterator         |      Enzo     |
| Traversal of notes/silences in a staff                 |                             |    Enzo       |  
| Representation of a musical piece                      |                      Iterator       |     Killian      |
| -Creation of musical elements (notes, silences)         |                             |     Killian, Enzo     |
| -Generation of the "pure" sound for a note              |                             |     Léo      |
| Addition of harmonics to the sound of a note           |           Decorator                   |     Enzo      |
| Application of an ADSR envelope to the sound of a note |           Decorator                  |     Killian     |
| Application of a vibrato to the sound of a note        |           Decorator                   |    Léo       |
| Addition of random noise to the sound of a note        |           Decorator                   |    Léo       |
| Synthesis of the bass drum sound                       |                             |           |
| Synthesis of the snare drum sound                      |                             |           |
| Synthesis of the cymbal sound                          |                             |           |
| Synthesis of the triangle sound                        |                             |           |
| Synthesis of the timpani sound                         |                             |           |
| Synthesis of the xylophone sound                       |                             |           |
| Definition of virtual instruments                      |                             |           |
| Synthesis of the ensemble piece sound                  |                             |           |
| Command line management                                |                             |           |

## Team

This project has been developed by:

- Lebas Enzo
- Monsterleet Léo
- Havez Killian
