import argparse
import json
import ssl
import sys
import urllib.request
from pathlib import Path


def request(method: str, url: str, token: str | None, body=None, headers=None, insecure=False):
    request_headers = headers or {}

    if token:
        request_headers["Authorization"] = f"Bearer {token}"

    context = ssl._create_unverified_context() if insecure else None
    req = urllib.request.Request(
        url,
        data=body,
        headers=request_headers,
        method=method,
    )

    with urllib.request.urlopen(req, context=context, timeout=60) as response:
        text = response.read().decode("utf-8")
        return response.status, json.loads(text) if text else None


def multipart_image_body(image_path: Path):
    boundary = "----lungXraySmokeTestBoundary"
    image_bytes = image_path.read_bytes()
    body = b"".join(
        [
            (f"--{boundary}\r\n").encode("utf-8"),
            (
                f'Content-Disposition: form-data; name="file"; filename="{image_path.name}"\r\n'
            ).encode("utf-8"),
            b"Content-Type: image/png\r\n\r\n",
            image_bytes,
            b"\r\n",
            (f"--{boundary}--\r\n").encode("utf-8"),
        ]
    )
    return body, {"Content-Type": f"multipart/form-data; boundary={boundary}"}


def main():
    parser = argparse.ArgumentParser(description="Run authenticated API smoke test.")
    parser.add_argument("--base-url", default="https://127.0.0.1:8443")
    parser.add_argument("--token", required=True, help="Firebase ID token.")
    parser.add_argument("--image", default="data/api_test_xray.png")
    parser.add_argument("--insecure", action="store_true", help="Allow local self-signed TLS.")
    args = parser.parse_args()

    base_url = args.base_url.rstrip("/")
    image_path = Path(args.image)

    if not image_path.is_absolute():
        image_path = Path.cwd() / image_path

    print("GET /health")
    _, health = request("GET", f"{base_url}/health", None, insecure=args.insecure)
    print(json.dumps(health, indent=2))

    print("GET /auth/me")
    _, me = request("GET", f"{base_url}/auth/me", args.token, insecure=args.insecure)
    print(json.dumps(me, indent=2))

    print("POST /consents")
    consent_body = json.dumps(
        {
            "consent_type": "privacy_notice",
            "consent_version": "v1.0",
            "accepted": True,
        }
    ).encode("utf-8")
    _, consent = request(
        "POST",
        f"{base_url}/consents",
        args.token,
        body=consent_body,
        headers={"Content-Type": "application/json"},
        insecure=args.insecure,
    )
    print(json.dumps(consent, indent=2))

    print("POST /predict")
    body, headers = multipart_image_body(image_path)
    _, prediction = request(
        "POST",
        f"{base_url}/predict",
        args.token,
        body=body,
        headers=headers,
        insecure=args.insecure,
    )
    print(json.dumps(prediction, indent=2))

    print("GET /history")
    _, history = request("GET", f"{base_url}/history", args.token, insecure=args.insecure)
    print(f"history_count={len(history)}")


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"Smoke test failed: {exc}", file=sys.stderr)
        raise
