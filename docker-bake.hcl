group "default" {
  targets = ["account", "front", "server", "cash", "convert", "rate", "notification", "transfer"]
}

target "account" {

  context = "./account-app"
  dockerfile = "Dockerfile"
  tags = ["account-app:0.0.4"]
}

target "front" {
  context = "./front-app"
  dockerfile = "Dockerfile"
  tags = ["front-app:0.0.14"]
}

target "server" {
  context = "./auth-server-app"
  dockerfile = "Dockerfile"
  tags = ["server-app:0.0.8"]
}

target "cash" {
  context = "./cash-app"
  dockerfile = "Dockerfile"
  tags = ["cash-app:0.0.2"]
}

target "convert" {
  context = "./convert-app"
  dockerfile = "Dockerfile"
  tags = ["convert-app:0.0.2"]
}

target "rate" {
  context = "./currency-rate-app"
  dockerfile = "Dockerfile"
  tags = ["rate-app:0.0.2"]
}

target "notification" {
  context = "./notification-app"
  dockerfile = "Dockerfile"
  tags = ["notification-app:0.0.2"]
}

target "transfer" {
  context = "./transfer-app"
  dockerfile = "Dockerfile"
  tags = ["transfer-app:0.0.2"]
}