const readline = require("readline");
const BASE_URL = "http://localhost:8080/api";
const rl = readline.createInterface({ input: process.stdin, output: process.stdout });
const ask = (q) => new Promise((r) => rl.question(q, r));

async function req(path, method = "GET", body = null) {
  const opts = { method, headers: {} };
  if (body) { opts.headers["Content-Type"] = "application/json; charset=utf-8"; opts.body = JSON.stringify(body); }
  const res = await fetch(`${BASE_URL}${path}`, opts);
  return { status: res.status, data: await res.json() };
}

async function main() {
  const idVend = Number(await ask("ID do Vendedor: "));
  const nomeVend = await ask("Nome do Vendedor: ");
  await req("/vendedores", "POST", { id: idVend, nome: nomeVend });
  while (true) {
    console.log("\n1. Catalogo | 2. Vender | 3. Pedidos | 0. Sair");
    const opc = (await ask("Opcao: ")).trim();
    if (opc === "0") break;
    if (opc === "1") console.log(await req("/catalogo"));
    else if (opc === "2") {
      const idProduto = Number(await ask("ID Produto: "));
      const quantidade = Number(await ask("Quantidade: "));
      console.log(await req("/vendas", "POST", { idVendedor: idVend, nomeVendedor: nomeVend, idProduto, quantidade }));
    } else if (opc === "3") console.log(await req("/vendas"));
  }
  rl.close();
}
main();