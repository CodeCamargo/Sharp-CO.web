$(document).ready(() => {
    $.ajax({
        url: "/preencheProfissionais",
        method: "GET",
        success: function(data){
            data.forEach(profissional => {
                $("#prof").append(`
                    <option value="${profissional}">${profissional}</option>
                `);
            });
            
        },
        error: function(erro){
            console.log(erro.message);
        }
    })
    $("#formCadastro").on("submit", function (e) {
        e.preventDefault();

        const prof = $("#prof").val() === "0" ? null : $("#prof").find(":selected").text();
        const serv = $("#serv").find(":selected").text();

        const form = this;
        const dados = {
            cliente: {
                nome: $("#nome").val().trim() || null ,
                email: $("#email").val().trim() || null,
                telefone: $("#tel").val().trim() || null
            },
            preferencia: [
                prof,
                serv
            ]
        };

        $.ajax({
            url: "/preCadastro",
            method: "POST",
            contentType: "application/json",
            data: JSON.stringify(dados),
            success: function () {
                form.reset();
                window.location.href = "/cadastro";
            },
            error: function (erro) {
                console.log("erro no post preCadastro");
            }
        })
    })
    $("#logar").on("click",()=>{
        window.location.href = "/telaLogin";
    })
})