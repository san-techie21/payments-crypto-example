"""Fraud scoring: keeps a keyed fingerprint of each device and caches the score of a payment."""

import hashlib
import hmac
import json
import os
from http.server import BaseHTTPRequestHandler, HTTPServer

MAX_BODY_BYTES = 64 * 1024
FINGERPRINT_KEY = os.urandom(32)


def device_fingerprint(device_id: str) -> str:
    """A keyed fingerprint, so a leaked table does not reveal device ids."""
    return hmac.new(FINGERPRINT_KEY, device_id.encode(), hashlib.sha256).hexdigest()


def cache_key(payment: dict) -> str:
    """The name of a cache entry. It protects nothing, so MD5 is harmless here."""
    return hashlib.md5(json.dumps(payment, sort_keys=True).encode(), usedforsecurity=False).hexdigest()


class ScoreHandler(BaseHTTPRequestHandler):
    def do_POST(self) -> None:
        length = min(int(self.headers.get("Content-Length", 0)), MAX_BODY_BYTES)
        payment = json.loads(self.rfile.read(length))
        answer = json.dumps({
            "device": device_fingerprint(str(payment.get("device_id", ""))),
            "cache": cache_key(payment),
        }).encode()
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.end_headers()
        self.wfile.write(answer)


if __name__ == "__main__":
    HTTPServer(("127.0.0.1", 8090), ScoreHandler).serve_forever()
