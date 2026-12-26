import jwt, datetime

SECRET = "SecretKey"  # la clé codée en dur trouvée dans AuthenticationService.java

payload = {
    "sub": "admin",  # on peut même mettre un username QUI N'EXISTE PAS, ex: "superadmin"
    "exp": datetime.datetime.utcnow() + datetime.timedelta(days=365)  # expiration qu'on choisit nous-mêmes
}

token = jwt.encode(payload, SECRET, algorithm="HS512")
print(token)
