"""Fresh-world smoke test using the actual Fabric dedicated server, not the GameTest flat world."""
from pathlib import Path
import os
import secrets
import socket
import struct
import subprocess
import time

RUN = Path("run")
RUN.mkdir(exist_ok=True)
password = secrets.token_hex(16)
(RUN / "eula.txt").write_text("eula=true\n", encoding="utf-8")
(RUN / "server.properties").write_text(
    "server-ip=127.0.0.1\nserver-port=25565\n"
    "enable-rcon=true\nrcon.port=25575\nrcon.password=" + password + "\n"
    "level-name=realm-smoke-world\nlevel-seed=20261205\n"
    "view-distance=3\nsimulation-distance=3\nmax-tick-time=120000\n",
    encoding="utf-8",
)

def exact(sock, count):
    data = bytearray()
    while len(data) < count:
        part = sock.recv(count - len(data))
        if not part:
            raise RuntimeError("RCON disconnected")
        data.extend(part)
    return bytes(data)

def packet(sock, request_id, kind, message):
    payload = struct.pack("<ii", request_id, kind) + message.encode() + b"\0\0"
    sock.sendall(struct.pack("<i", len(payload)) + payload)
    size = struct.unpack("<i", exact(sock, 4))[0]
    if not 10 <= size <= 65536:
        raise RuntimeError("Invalid RCON packet length")
    response = exact(sock, size)
    rid, _ = struct.unpack("<ii", response[:8])
    if rid == -1:
        raise RuntimeError("RCON rejected authentication")
    return response[8:-2].decode(errors="replace")

def command(sock, message):
    result = packet(sock, 2, 2, message)
    print(message + " => " + result, flush=True)
    return result

log_path = RUN / "realm-smoke.log"
with log_path.open("w", encoding="utf-8") as log:
    process = subprocess.Popen(["gradle", "runServer", "--no-daemon"], stdout=log, stderr=subprocess.STDOUT)
    connection = None
    try:
        deadline = time.monotonic() + 180
        while time.monotonic() < deadline:
            if process.poll() is not None:
                raise RuntimeError("Dedicated server exited before becoming ready")
            try:
                connection = socket.create_connection(("127.0.0.1", 25575), timeout=2)
                connection.settimeout(45)
                packet(connection, 1, 3, password)
                break
            except (OSError, RuntimeError):
                if connection is not None:
                    connection.close()
                    connection = None
                time.sleep(2)
        if connection is None:
            raise RuntimeError("Dedicated server failed to start RCON")
        result = command(connection, "blossom check")
        if "LANDING_OK linyu-greeter:blossom_realm" not in result or "LANDING_OK linyu-greeter:astral_archipelago" not in result:
            raise RuntimeError("Arrival search failed: " + result)
        print("Both actual arrival searches passed", flush=True)
        # Only validate arrival for this targeted regression; avoid unrelated terrain tests.
    finally:
        if connection is not None:
            try:
                command(connection, "stop")
            except (OSError, RuntimeError):
                pass
            connection.close()
        try:
            process.wait(timeout=45)
        except subprocess.TimeoutExpired:
            process.terminate()
            try:
                process.wait(timeout=10)
            except subprocess.TimeoutExpired:
                process.kill()
        print(log_path.read_text(encoding="utf-8", errors="replace")[-14000:], flush=True)
