group "default" {
  targets = ["account", "front", "server", "cash", "convert", "rate", "notification", "transfer"]
}

variable "IMAGE_PREFIX" {
  default = "ghcr.io/ism-ektb"
}

target "account" {

  context = "."
  dockerfile = "./account-app/Dockerfile"
  tags = ["${IMAGE_PREFIX}/my-bank-account-app:0.1.0"]
}

target "front" {
  context = "."
  dockerfile = "./front-app/Dockerfile"
  tags = ["${IMAGE_PREFIX}/my-bank-front-app:0.1.14"]
}

target "server" {
  context = "."
  dockerfile = "./auth-server-app/Dockerfile"
  tags = ["${IMAGE_PREFIX}/my-bank-auth-server-app:0.1.10"]
}

target "cash" {
  context = "."
  dockerfile = "./cash-app/Dockerfile"
  tags = ["${IMAGE_PREFIX}/my-bank-cash-app:0.1.0"]
}

target "convert" {
  context = "."
  dockerfile = "./convert-app/Dockerfile"
  tags = ["${IMAGE_PREFIX}/my-bank-convert-app:0.1.0"]
}

target "rate" {
  context = "."
  dockerfile = "./currency-rate-app/Dockerfile"
  tags = ["${IMAGE_PREFIX}/my-bank-currency-rate-app:0.1.0"]
}

target "notification" {
  context = "."
  dockerfile = "./notification-app/Dockerfile"
  tags = ["${IMAGE_PREFIX}/my-bank-notification-app:0.1.0"]
}

target "transfer" {
  context = "."
  dockerfile = "./transfer-app/Dockerfile"
  tags = ["${IMAGE_PREFIX}/my-bank-transfer-app:0.1.0"]
}