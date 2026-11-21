import json
import urllib.error
import urllib.request

BASE_URL = "http://localhost:8080/api"


def requisicao(caminho, metodo="GET", dados=None):
    url = f"{BASE_URL}{caminho}"
    corpo = json.dumps(dados).encode("utf-8") if dados is not None else None
    req = urllib.request.Request(url, data=corpo, method=metodo)
    if dados is not None:
        req.add_header("Content-Type", "application/json; charset=utf-8")
    try:
        with urllib.request.urlopen(req) as resp:
            return resp.status, json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read().decode("utf-8"))


def main():
    print("=== CLIENTE PYTHON - API DE ELETRONICOS ===")
    id_vend = int(input("ID do Vendedor: "))
    nome_vend = input("Nome do Vendedor: ")
    requisicao("/vendedores", "POST", {"id": id_vend, "nome": nome_vend})

    while True:
        print("\n1. Listar Catalogo")
        print("2. Realizar Venda")
        print("3. Listar Pedidos Confirmados")
        print("0. Sair")
        opc = input("Escolha: ").strip()

        if opc == "0":
            break
        elif opc == "1":
            status, dados = requisicao("/catalogo", "GET")
            print(f"[{status}] Catalogo:", json.dumps(dados, indent=2, ensure_ascii=False))
        elif opc == "2":
            id_prod = int(input("ID do Produto: "))
            qtd = int(input("Quantidade: "))
            status, dados = requisicao(
                "/vendas",
                "POST",
                {
                    "idVendedor": id_vend,
                    "nomeVendedor": nome_vend,
                    "idProduto": id_prod,
                    "quantidade": qtd,
                },
            )
            print(f"[{status}] Resposta da Venda:", json.dumps(dados, indent=2, ensure_ascii=False))
        elif opc == "3":
            status, dados = requisicao("/vendas", "GET")
            print(f"[{status}] Pedidos:", json.dumps(dados, indent=2, ensure_ascii=False))
        else:
            print("Opcao invalida.")


if __name__ == "__main__":
    main()