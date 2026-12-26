# Preuves de concept — Audit JWT

- `forge_jwt.py` : forge un JWT valide pour le compte "admin" en utilisant la clé de signature faible trouvée dans le code source (`AuthenticationService.java`), sans connaître le mot de passe réel.
- `forge_jwt2.py` : forge un JWT valide pour un utilisateur totalement inexistant (`ghost_user_inexistant`), prouvant que le backend n'authentifie jamais l'existence réelle du compte.

Usage :
```bash
pip3 install pyjwt --break-system-packages
python3 forge_jwt.py
curl -i http://localhost:8081/api/cars -H "Authorization: Bearer <token_généré>"
```
