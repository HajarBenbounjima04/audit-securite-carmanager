import jwt, datetime

SECRET = "SecretKey"
payload = {
    "sub": "hacker_fantome",
    "exp": datetime.datetime.now(datetime.UTC) + datetime.timedelta(days=365)
}
token = jwt.encode(payload, SECRET, algorithm="HS512")
print(token)
