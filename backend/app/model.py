import threading

import torch
import torch.nn as nn

from PIL import Image
from torchvision.models import densenet121

from .config import CLASS_NAMES, INPUT_SIZE, MODEL_NAME, MODEL_PATH, MODEL_VERSION, TORCH_NUM_THREADS
from .image_utils import preprocess_image

if TORCH_NUM_THREADS > 0:
    torch.set_num_threads(TORCH_NUM_THREADS)

device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
_model = None
_model_lock = threading.Lock()


def build_model():
    model = densenet121(weights=None)

    model.classifier = nn.Sequential(
        nn.Linear(model.classifier.in_features, 512),
        nn.ReLU(),
        nn.Dropout(0.4),
        nn.Linear(512, len(CLASS_NAMES))
    )

    return model


def load_model():
    global _model

    if _model is not None:
        return _model

    with _model_lock:
        if _model is not None:
            return _model

        if not MODEL_PATH.exists():
            raise FileNotFoundError(f"Model file not found: {MODEL_PATH}")

        checkpoint = torch.load(MODEL_PATH, map_location=device)

        if isinstance(checkpoint, nn.Module):
            model = checkpoint
        else:
            model = build_model()

            if isinstance(checkpoint, dict) and "model_state_dict" in checkpoint:
                checkpoint = checkpoint["model_state_dict"]
            elif isinstance(checkpoint, dict) and "state_dict" in checkpoint:
                checkpoint = checkpoint["state_dict"]

            model.load_state_dict(checkpoint)

        model.to(device)
        model.eval()

        _model = model
        return _model


def predict(image: Image.Image):
    model = load_model()

    image_tensor = preprocess_image(image)
    image_tensor = image_tensor.to(device)

    with torch.no_grad():
        outputs = model(image_tensor)
        probabilities = torch.softmax(outputs, dim=1)
        confidence, prediction = torch.max(probabilities, dim=1)

    probability_values = probabilities.squeeze(0).tolist()

    return {
        "prediction": CLASS_NAMES[prediction.item()],
        "confidence": float(confidence.item()),
        "probabilities": {
            class_name: float(probability_values[index])
            for index, class_name in enumerate(CLASS_NAMES)
        }
    }


def get_model_info():
    return {
        "model_name": MODEL_NAME,
        "model_version": MODEL_VERSION,
        "classes": CLASS_NAMES,
        "input_size": {
            "width": INPUT_SIZE[0],
            "height": INPUT_SIZE[1]
        },
        "device": str(device),
        "model_file": MODEL_PATH.name,
        "model_loaded": _model is not None
    }

