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
        prefix = "execute in linyu-greeter:blossom_realm "
        result = command(connection, prefix + "run forceload add 128 -128")
        if "Marked chunk" not in result and "already marked" not in result:
            raise RuntimeError("Blossom Realm was not accessible: " + result)
        deadline = time.monotonic() + 90
        while time.monotonic() < deadline:
            result = command(connection, prefix + "positioned 136 80 -120 if loaded ~ ~ ~")
            if "Test passed" in result:
                break
            time.sleep(2)
        else:
            raise RuntimeError("The fresh realm chunk was not loaded")
        surface = prefix + "positioned 136 80 -120 positioned over motion_blocking_no_leaves "
        if "Test passed" not in command(connection, surface + "unless block ~ ~-1 ~ minecraft:air"):
            raise RuntimeError("Generated realm column has no terrain at its motion-blocking surface")
        biomes = ("blossom_grove", "starlit_meadow", "moonpetal_lake", "crystal_highlands", "twilight_wetlands")
        matched = next((name for name in biomes if "Test passed" in command(
            connection, surface + "if biome ~ ~ ~ linyu-greeter:" + name)), None)
        if matched is None:
            raise RuntimeError("Generated terrain did not use a Blossom Realm biome")
        print("Blossom Realm fresh-chunk smoke passed: " + matched, flush=True)
        command(connection, prefix + "run forceload remove 128 -128")
        sky = "execute in linyu-greeter:astral_archipelago "
        def load_sky(x, z):
            result = command(connection, sky + f"run forceload add {x} {z}")
            if "Marked chunk" not in result and "already marked" not in result:
                raise RuntimeError("Astral dimension inaccessible: " + result)
            deadline = time.monotonic() + 60
            while time.monotonic() < deadline:
                if "Test passed" in command(connection, sky + f"positioned {x} 132 {z} if loaded ~ ~ ~"):
                    return
                time.sleep(2)
            raise RuntimeError("Astral chunk was not loaded")
        load_sky(8, 8)
        for y in (0, 240):
            if "Test passed" not in command(connection, sky + f"if block 8 {y} 8 minecraft:air"):
                raise RuntimeError("Astral vertical void envelope violated")
        if "Test passed" not in command(connection, sky + "positioned 8 132 8 positioned over motion_blocking_no_leaves unless block ~ ~-1 ~ minecraft:air"):
            raise RuntimeError("Central Astral island has no surface")
        if "Test passed" not in command(connection, sky + "unless block 8 132 8 minecraft:air"):
            raise RuntimeError("Central Astral island has no solid core")
        sky_biomes = ("zephyr_gardens", "nimbus_canopy", "prism_crown")
        sky_biome = next((name for name in sky_biomes if "Test passed" in command(
            connection, sky + "positioned 8 132 8 positioned over motion_blocking_no_leaves if biome ~ ~ ~ linyu-greeter:" + name)), None)
        if sky_biome is None:
            raise RuntimeError("Astral island uses unexpected biome")
        print("Astral central island verified: " + sky_biome, flush=True)
        command(connection, sky + "run forceload remove 8 8")
        # Find a gap at the principal island altitude, using only a handful of chunks.
        gap = None
        for x, z in ((384, 0), (768, 0), (0, 768), (-768, 0), (1024, 1024)):
            load_sky(x, z)
            if "Test passed" in command(connection, sky + f"if block {x} 132 {z} minecraft:air"):
                gap = (x, z)
            command(connection, sky + f"run forceload remove {x} {z}")
            if gap is not None:
                break
        if gap is None:
            raise RuntimeError("No air gap sampled at the main island altitude")
        print("Astral sky smoke passed: central land, vertical void, core-altitude gap " + str(gap), flush=True)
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
