$(document).ready(()=>{
    $(".dia").on("click", function(){
        if($(this).attr("data-date") !== "indisponivel"){
        $(".dia").removeClass("selecionado");
        $(this).addClass("selecionado");
        $(".conclusao").addClass("oculto");
        
        $("#horario").html("");
        const dados = {
            profissional:{
            nome: $("#prof").val()
            },
            data: $(this).attr("data-date")
        };
        $.ajax({
            url: "/horariosDisponiveis",
            method: "POST",
            contentType: "application/json",
            data: JSON.stringify(dados),
            success: function(listaHorario){
                listaHorario.forEach( (horario)=>{
                    let hourMinute = horario.substring(0,5);
                    $("#horario").append(`<button type="button" class="btn btn-secondary btn-sm w-auto botaoHorario" id="${horario}">${hourMinute}</button>`)
                } )
            },
            error: function(erro){
                Swal.fire({
                    title: "Ops!",
                    text: erro.responseJSON?.mensagem || "Não foi possivel Agendar.",
                    icon: "error",
                    confirmButtonText: "Entendi"
                })
            }
        })
    }
    })
    $(document).on("click", ".botaoHorario", function() {
        $(".botaoHorario").removeClass("selecionado");
        $(this).addClass("selecionado");
        $(".conclusao").removeClass("oculto");
    });
    $("#cancelar").on("click",()=>{
        $(".botaoHorario").removeClass("selecionado");
        $(".conclusao").addClass("oculto");
    })
    $.ajax({
        url: "/dadosAgenda",
        method: "GET",
        success:function(data){
            console.log(data.login)
            $("#id").text(data.login);
            data.profissionais.forEach(profissional => {
                $("#prof").append(
                    `<option value ="${profissional}">${profissional}</option>`
                )
            });
            data.servicos.forEach(servico => {
                $("#serv").append(
                    `<option value ="${servico}">${servico}</option>`
                )
            });
        },
        error:function(erro){
            Swal.fire({
                title: "Ops!",
                text: erro.responseJSON?.mensagem || "Não foi possivel Agendar.",
                icon: "error",
                confirmButtonText: "Entendi"
            })
        }
    });
    function cardDinamico(){
    const hoje = new Date();
    let data = new Date(hoje);

    for (let i = 1; i <= 6; i++) {
    const diaSemana = data.getDay() + 1;
    const $card = $(`#card${i}`);

    if (diaSemana === 1) {
        
        i--;
        data.setDate(data.getDate() + 1);
        continue;
    }

    if (diaSemana === 7) {
        $card.parent().addClass("fimSemana");
        $card.find("#titulo").text("Final de semana");
        $card.find("#texto").text("");

        $card.parent().attr("data-date", "indisponivel");
        
        data.setDate(data.getDate() + 2 );
    } else {
        const nomeDia = data.toLocaleDateString("pt-BR", {
            weekday: "short"
        }).replace(".", "").toUpperCase();

        $card.find("#titulo").text(nomeDia);
        $card.find("#texto").text(data.getDate());

        $card.parent().attr("data-date", data.toLocaleDateString("en-CA"));

        data.setDate(data.getDate() + 1);
    }
    }
    }
    cardDinamico();
    

    $("#prof").on("change", function(){
        $("#horario").empty();
        $(".dia").removeClass("selecionado");
        $(".conclusao").addClass("oculto");
        if( $(this).val()=== "0"){
            $(".dia").addClass("indisponivel");
        }else{
            for (let i = 1; i <= 6; i++) {
            const $card = $(`#card${i}`);

            if($card.parent().attr("data-date") !== "indisponivel"){
                const dados = {
                profissional: {
                    nome: $(this).val()
                },
                    data: $card.parent().attr("data-date")
                };
                $.ajax({
                    url: "/diaDisponivel",
                    method: "POST",
                    contentType: "application/json",
                    data: JSON.stringify(dados),
                    success: function(resposta){
                        if(resposta){
                            $card.parent().removeClass("indisponivel")
                        }
                        else(
                            $card.parent().addClass("indisponivel")
                        )
                    },
                    error: function(erro){
                        Swal.fire({
                            title: "Ops!",
                            text: erro.responseJSON?.mensagem || "Não foi possivel Agendar.",
                            icon: "error",
                            confirmButtonText: "Entendi"
                        })
                    }
                })
            }
            }
        }
        
    })
    $("#formAgenda").on("submit",function(e){
        e.preventDefault();
        const nome = $("#prof option:selected").val();
        const data = $(".dia.selecionado").attr("data-date");
        const horario = $(".botaoHorario.selecionado").attr("id");
        const login = $("#id").text();
        const servico = $("#serv option:selected").val();

        const dados = {
            nomeProf : nome,
            data : data,
            horario : horario,
            login : login,
            nomeServico : servico
        }

        $.ajax({
            url: "/cadastraAgendamento",
            method: "POST",
            contentType: "application/json",
            data: JSON.stringify(dados),
            success: function(){
                $("#prof").val("0");
                $("#serv").val("empty");
                $(".dia").removeClass("selecionado");
                $(".dia").addClass("indisponivel");
                $("#horario").empty();
                $(".conclusao").addClass("oculto");
                Swal.fire({
                    toast: true,
                    position: "top-end",
                    icon: "success",
                    title: "Agendamento feito!",
                    showConfirmButton: false,
                    timer: 3000,
                    timerProgressBar: true
                });
            },
            error: function(erro){
                Swal.fire({
                    title: "Ops!",
                    text: erro.responseJSON?.mensagem || "Não foi possivel Agendar.",
                    icon: "error",
                    confirmButtonText: "Entendi"
                })
            }
        })
    })
    
    

})