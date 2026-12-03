"""Ejecutar solo sobre una base de prueba con el backend activo."""
import base64, getpass, json, os, urllib.request, urllib.error, uuid
BASE="http://127.0.0.1:8080/api/"
admin=os.getenv("DSS_ADMIN_PASSWORD") or getpass.getpass("Contraseña de admin (demo): ")
user=os.getenv("DSS_USER_PASSWORD") or getpass.getpass("Contraseña de user (demo): ")
class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None
opener=urllib.request.build_opener(NoRedirect())
def call(method,path,expected,auth=None,body=None):
    headers={"Accept":"application/json"}
    if body is not None: headers["Content-Type"]="application/json"
    if auth: headers["Authorization"]="Basic "+base64.b64encode((auth[0]+":"+auth[1]).encode()).decode()
    req=urllib.request.Request(BASE+path, data=None if body is None else json.dumps(body).encode(),headers=headers,method=method)
    try:
        with opener.open(req,timeout=15) as r: code,data=r.status,r.read()
    except urllib.error.HTTPError as e: code,data=e.code,e.read()
    assert code==expected, f"{method} {path}: esperado {expected}, recibido {code}"
    print(f"OK {method} {path}: {code}")
    return json.loads(data) if data and code<300 else None
A=("admin",admin); U=("user",user)
assert isinstance(call("GET","products",200),list)
assert len(call("GET","stores",200))>=1
call("GET","admin/me",401);call("GET","admin/me",401,("admin",admin+"_incorrecta"));call("GET","admin/me",403,U);call("GET","admin/me",200,A)
product={"name":"Prueba P3 "+str(uuid.uuid4()),"price":9.95,"stock":2}
call("POST","products",401,body=product);call("POST","products",403,U,product)
p=call("POST","products",201,A,product);pid=p["id"]
try:
    updated={"name":product["name"]+" editado","price":10.95,"stock":3}
    call("PUT",f"products/{pid}",401,body=updated)
    call("PUT",f"products/{pid}",403,U,updated)
    call("PUT",f"products/{pid}",400,A,{**updated,"price":0})
    edited=call("PUT",f"products/{pid}",200,A,updated)
    assert edited["id"]==pid and edited["name"]==updated["name"] and edited["price"]==10.95 and edited["stock"]==3
    assert call("GET",f"products/{pid}",200)["stock"]==3
    call("PUT",f"products/{pid}",200,A,product)
    call("DELETE",f"products/{pid}",403,U)
    order={"requestId":str(uuid.uuid4()),"items":[{"productId":pid,"quantity":1}]}
    call("POST","orders",401,body=order)
    receipt=call("POST","orders",201,U,order);assert receipt["total"]==9.95 and receipt["status"]=="CONFIRMED"
    retry=call("POST","orders",200,U,order);assert retry["id"]==receipt["id"]
    assert call("GET",f"products/{pid}",200)["stock"]==1
    call("POST","orders",409,U,{"requestId":str(uuid.uuid4()),"items":[{"productId":pid,"quantity":2}]})
    assert call("GET",f"products/{pid}",200)["stock"]==1
finally:
    call("DELETE",f"products/{pid}",204,A)
call("GET",f"products/{pid}",404)
print("Pruebas REST completas: OK. El pedido académico permanece en H2.")
