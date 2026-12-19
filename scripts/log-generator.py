#!/usr/bin/env python3
"""Synthetic HTTP access log generator for Spark Structured Streaming."""

from datetime import datetime
import os
import random
import time

URLS = [
    "www.quicloud.com",
    "www.cloudera.com",
    "www.infiniteskills.com",
    "flume.apache.org",
    "hadoop.apache.org",
    "console.amazon.com",
    "www.globalknowledge.com",
    "www.gigaom.com",
]

PATHS = [
    "/index.html",
    "/contact.html",
    "/contact/submit.html",
    "/about.html",
    "/products.html",
    "/services.html",
    "/support.html",
]

HTTP_STATUSES = [
    100, 101, 102, 200, 201, 202, 203, 204, 205, 206, 207, 226,
    300, 301, 302, 303, 304, 305, 307,
    400, 401, 402, 403, 404, 405, 406, 407, 408, 409, 410, 411, 412, 413, 414, 415, 416, 417, 422, 423, 424, 426,
    500, 501, 502, 503, 504, 505, 507, 510,
]


def build_ip() -> str:
    return ".".join(str(random.randrange(0, 255)) for _ in range(4))


def generate_logs(num_lines: int = 1000, output_file: str | None = None) -> None:
    handle = open(output_file, "a", encoding="utf-8") if output_file else None
    try:
        for count in range(num_lines):
            if count > 0 and count % 50 == 0:
                time.sleep(0.05)
            line = (
                f"HTTP,{random.choice(HTTP_STATUSES)},{random.choice(URLS)},"
                f"{random.choice(PATHS)},{build_ip()},{datetime.now()}\n"
            )
            print(line, end="")
            if handle:
                handle.write(line)
    finally:
        if handle:
            handle.close()


if __name__ == "__main__":
    num_lines = int(os.getenv("LOG_BATCH_SIZE", "1000"))
    output_file = os.getenv("LOG_OUTPUT_FILE")
    generate_logs(num_lines=num_lines, output_file=output_file)
