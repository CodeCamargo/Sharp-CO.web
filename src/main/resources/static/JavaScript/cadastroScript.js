$(document).ready(()=>{
    $.ajax({
        url:"/preCadastro",
        method:"GET",
        success:function(data){
            if(data !== null){
                if(data.nome) $("#nome").val(data.nome);
                if(data.email) $("#email").val(data.email);
                if(data.telefone) $("#tel").val(data.telefone);
            }
        },
        error:function(erro){
            Swal.fire({
                    title: "Ops!",
                    text: erro.responseJSON?.mensagem || "Não foi possivel retornar pré cadastro.",
                    icon: "error",
                    confirmButtonText: "Entendi"
                })
        }
    })
    $("#volta").on("click", ()=>{
        window.location.href = "/home";
    })
    $("#formCadastro").on("submit", function(e){
        e.preventDefault();
        
        console.log("entrou no log");
        const form = this;
        const dados = {
            usuario : {
                login: $("#login").val(),
                senha: $("#senha").val()
            },
            cliente : {
                nome: $("#nome").val(),
                email: $("#email").val(),
                telefone: $("#tel").val()
            }
        }
        $.ajax({
            url:"/cadastro",
            method: "POST",
            contentType: "application/json",
            data: JSON.stringify(dados),
            success: function(data){
                if(data !== null){
                    form.reset();
                    window.location.href = "/agenda";
                }
            },
            error: function(erro){
                Swal.fire({
                    title: "Ops!",
                    text: erro.responseJSON?.mensagem || "Não foi possivel fazer cadastro.",
                    icon: "error",
                    confirmButtonText: "Entendi"
                })
            }
        })
    })
})