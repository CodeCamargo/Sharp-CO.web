$(document).ready(()=>{
    $("#voltar").on("click",()=>{
        window.location.href = "/home";
    })
    $("#formLogin").on("submit",function(e){
        e.preventDefault();

        const form = this;
        const usuario = {
            login : $("#login").val(),
            senha : $("#senha").val()
        }
        $.ajax({
            url: "/login",
            method: "POST",
            contentType: "application/json",
            data: JSON.stringify(usuario),
            success: function(resposta){
                form.reset();
                window.location.href = "/" + resposta;
            },
            error: function(erro){
                Swal.fire({
                    title: "Ops!",
                    text: erro.responseJSON?.mensagem || "Não foi possivel fazer login.",
                    icon: "error",
                    confirmButtonText: "Entendi"
                })
            }
        })
    })
})