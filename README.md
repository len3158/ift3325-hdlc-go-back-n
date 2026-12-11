# HDLC-style Link Protocol with Go-Back-N (Java)

A university networking project (**IFT3325 – Téléinformatique**, Université de Montréal, fall 2019).
It is a simplified **HDLC** data-link protocol written from scratch in Java, running over TCP sockets: a *Sender* transfers a text file to a *Receiver* reliably, even though a noise generator randomly drops and corrupts frames along the way.

> Authors: Lenny Siemeni & Mathieu Matos. The code comments are in French (as submitted).

## Goals of the assignment

- Build the **frame format**: flags, frame type, sequence number, payload and CRC.
- Do **bit stuffing** so the `01111110` flag never shows up inside a frame.
- Compute and check a **CRC-CCITT** checksum (`x¹⁶ + x¹² + x⁵ + 1`) by polynomial division.
- Recover from errors with a **Go-Back-N sliding window**, using acknowledgements, rejects, timeouts and polling.
- Simulate an unreliable channel and show that the transfer still ends correctly.

## How it works

```
 Sender                                                   Receiver
 ──────                                                   ────────
 C (window = 7)  ───────────────────────────────────────▶  A 0
 I 0, I 1, … I 6 ───────────────────────────────────────▶  A n   (cumulative ack)
           ✗ frame lost / corrupted (5% chance) ✗          R n   (reject: expected n)
 Go-Back-N: resend from n ───────────────────────────────▶
 timeout (3s) → P (poll) ───────────────────────────────▶  A n
 F (end) ───────────────────────────────────────────────▶  writes the file
```

**Frame on the wire:** `01111110 | type | num | data… | CRC (16 bits) | 01111110`, bit-stuffed between the flags.

| Type | Meaning |
|:---:|---|
| `C` | connection request (`num` = window size) |
| `I` | information frame (one line of the input file) |
| `A` | acknowledgement (`num` = next expected frame) |
| `R` | reject (go back to `num`) |
| `P` | poll (asks the receiver for its state) |
| `F` | end of transmission |

### Code map

| Package | Contents |
|---|---|
| `main` | `Sender` (the Go-Back-N window and retransmission logic) and `Receiver` (in-order delivery, ACK/REJ) |
| `dataStream` | `DataFrame` (serialization, frame types), `DataStream` (framed I/O over a socket), `DataStreamVector` (bit vector) |
| `crc` | `PolynomialGenerator` (CRC-CCITT), `BitStuffing`, `Buffer` (byte buffer) |
| `exceptions` | `ErrorGenerator`, a `DataStream` that drops or corrupts 5% of frames, plus the CRC and deserialization exceptions |
| `listeners` | `Server`, which accepts the TCP connection |

The class diagram is in [`docs/class-diagram.puml`](docs/class-diagram.puml) (PlantUML).

## Running it

Requirements: **Java 17+** and **Maven**.

```bash
mvn package            # compiles, runs the 18 unit tests, builds target/hdlc.jar
```

Start the receiver first, then the sender in a second terminal:

```bash
# Terminal 1: listen on port 9876, write what arrives to messageRecu.txt
java -cp target/hdlc.jar main.Receiver 9876 messageRecu.txt

# Terminal 2: send a file to localhost:9876 (0 = Go-Back-N mode)
java -cp target/hdlc.jar main.Sender localhost 9876 samples/semaine3.txt 0
```

Both sides log every frame, along with the errors the noise generator injects (`envoi-trame-perdue`, `rejete-trame-corrompue`, …). Then check that the transfer was correct:

```bash
cmp samples/semaine3.txt messageRecu.txt && echo "identical"
```

The `samples/` folder has some of my class notes, used as input files.

## 2026 revamp

- Moved to a standard **Maven** layout (`src/main/java`, `src/test/java`) with JUnit 4.13. It used to be an IntelliJ-only project with committed `out/` and `javadoc/` folders.
- **Bug fix:** the noise generator corrupted the payload *in place*, and that `Buffer` is shared with the sender's window. The retransmitted frame then got a new, valid CRC over the corrupted data, so the error reached the output file. It now corrupts a copy.
- **Bug fix:** the text after the last newline in the input (including that final `\n`) was never sent.
- `Sender` now uses its `<host>` argument (it was hardcoded to `localhost`), and `Receiver` takes an optional output path.
