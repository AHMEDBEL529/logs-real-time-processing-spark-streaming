# Real-Time Log Processing with Spark Streaming, Elasticsearch & Kibana

A real-time log analytics pipeline that generates synthetic HTTP access logs, ingests and processes them with **Apache Spark Structured Streaming** (Scala + SBT), indexes them into **Elasticsearch**, and visualizes live metrics in **Kibana**.

**Demo video:** https://youtu.be/bJTpaCeu6nY

## Architecture

![Spark Streaming to Elasticsearch and Kibana architecture](https://user-images.githubusercontent.com/77440761/166689592-79b16001-238b-4ce5-811c-930e8a42ed86.png)

## Project Structure

```text
.
├── build.sbt                     # SBT project & Spark/Elasticsearch dependencies
├── project/
│   └── build.properties          # SBT version configuration
├── src/main/scala/
│   └── Main.scala                # Spark Structured Streaming app -> Elasticsearch sink
├── scripts/
│   ├── log-generator.py          # Synthetic HTTP log generator (CSV)
│   └── run-generator.sh          # Continuously drops CSV batches into data/
└── data/                         # Watched input directory for incoming log batches
```

## Prerequisites

- Java 8 or 11 & **SBT** (`1.5+`)
- **Python 3** (for the log generator)
- **Elasticsearch** (`7.x`, default `127.0.0.1:9200`) and **Kibana** running locally

## Quick Start

```bash
git clone https://github.com/AHMEDBEL529/logs-real-time-processing-spark-streaming.git
cd logs-real-time-processing-spark-streaming
chmod +x scripts/run-generator.sh scripts/log-generator.py
```

### 1. Start the Log Generator

```bash
./scripts/run-generator.sh
```

This creates timestamped CSV log files in `data/` every 5 seconds.

### 2. Run the Spark Structured Streaming Application

In a second terminal:

```bash
sbt run
```

Optional environment variables:

| Variable | Default | Description |
| --- | --- | --- |
| `ES_NODES` | `127.0.0.1` | Elasticsearch host |
| `ES_PORT` | `9200` | Elasticsearch HTTP port |
| `ES_RESOURCE` | `index-2/logs-1` | Target Elasticsearch index/type |
| `STREAM_INPUT_DIR` | `data` | Directory watched by Spark Structured Streaming |
| `CHECKPOINT_DIR` | `checkpoint` | Spark streaming checkpoint directory |

### 3. Visualize in Kibana

Open Kibana (default `http://localhost:5601`), create an index pattern matching `index-2`, and build visualizations over `HTTP_status`, `URL`, `path`, `IP`, and `time_stamp`.
