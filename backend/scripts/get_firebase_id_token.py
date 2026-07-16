import argparse
import getpass
import json
import sys
import urllib.error
import urllib.request
from pathlib import Path

BACKEND_DIR = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(BACKEND_DIR))

from app.config import FIREBASE_WEB_API_KEY


FIREBASE_ERROR_HINTS = {
    "CONFIGURATION_NOT_FOUND": (
        "Firebase Authentication configuration was not found. "
        "Enable Email/Password under Firebase Console > Authentication > Sign-in method. "
        "Also make sure FIREBASE_WEB_API_KEY belongs to the same Firebase project."
    ),
    "EMAIL_NOT_FOUND": "No Firebase test user was found for this email.",
    "INVALID_LOGIN_CREDENTIALS": "Email or password is incorrect.",
    "INVALID_PASSWORD": "Password is incorrect.",
    "USER_DISABLED": "This Firebase user is disabled.",
    "OPERATION_NOT_ALLOWED": "Email/Password sign-in is not enabled for this Firebase project.",
    "API_KEY_INVALID": "FIREBASE_WEB_API_KEY is invalid or belongs to a different project.",
}


def explain_firebase_error(detail: str) -> str:
    try:
        payload = json.loads(detail)
        error_code = payload["error"]["message"]
    except (json.JSONDecodeError, KeyError, TypeError):
        return detail

    hint = FIREBASE_ERROR_HINTS.get(error_code, "Firebase sign-in request failed.")
    return f"{error_code}: {hint}"


def get_id_token(email: str, password: str) -> str:
    if not FIREBASE_WEB_API_KEY:
        raise RuntimeError("FIREBASE_WEB_API_KEY is not configured in backend/.env.")

    url = (
        "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword"
        f"?key={FIREBASE_WEB_API_KEY}"
    )
    payload = json.dumps(
        {
            "email": email,
            "password": password,
            "returnSecureToken": True,
        }
    ).encode("utf-8")
    request = urllib.request.Request(
        url,
        data=payload,
        headers={"Content-Type": "application/json"},
        method="POST",
    )

    try:
        with urllib.request.urlopen(request, timeout=120) as response:
            data = json.loads(response.read().decode("utf-8"))
    except urllib.error.HTTPError as exc:
        detail = exc.read().decode("utf-8")
        raise RuntimeError(f"Firebase sign-in failed: {explain_firebase_error(detail)}") from exc

    return data["idToken"]


def main():
    parser = argparse.ArgumentParser(description="Get Firebase ID token for API testing.")
    parser.add_argument("email", help="Firebase Authentication test user email.")
    parser.add_argument(
        "--password",
        help="Test user password. If omitted, it is requested securely.",
    )
    args = parser.parse_args()

    password = args.password or getpass.getpass("Firebase password: ")
    print(get_id_token(args.email, password))


if __name__ == "__main__":
    main()
