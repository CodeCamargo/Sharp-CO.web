$(document).ready(()=>{
    let list;
    function buscaAgenda(){
        $.ajax({
        url:"/agendamentoProfissional",
        method: "GET",
        success: function(data){
            $("#login").text(data.login);
            list = data.lista;

            $("#bTodosAgendamentos").empty();
            list.forEach(agendamento => {
                const [ano, mes, dia] = agendamento.data.split("-");
                const formata = `${dia}/${mes}`;
                $("#bTodosAgendamentos").append(`
                    <tr data-id="${agendamento.id}">
                    <td>${agendamento.cliente.nome}</td>
                    <td>${formata}</td>
                    <td>${agendamento.horario.substring(0,5)}</td>
                    <td>${agendamento.servico?.nome||""}</td>
                    <td>${agendamento.status}</td>
                    <td>
                        <button class="btn btn-warning btnConcluido">concluido</button>
                        <button class="btn btn-danger btnCancela">cancelar</button>
                    </td>
                    </tr>
                `);                
            });
            const hoje = new Date().toLocaleDateString("en-CA");
            const agendamentoHoje = list.filter(
                agendamento => agendamento.data == hoje
            );
            let agendado = 0;
            let concluido = 0;
            let cancelado = 0;
            $("#bAgendamentoHoje").empty();
            agendamentoHoje.forEach(agendamento=>{
                $("#bAgendamentoHoje").append(`
                    <tr data-id="${agendamento.id}">
                    <td>${agendamento.cliente.nome}</td>
                    <td>${agendamento.horario.substring(0,5)}</td>
                    <td>${agendamento.servico?.nome||""}</td>
                    <td>${agendamento.status}</td>
                    <td>
                        <button class="btn btn-warning btnConcluido">concluido</button>
                        <button class="btn btn-danger btnCancela">cancelar</button>
                    </td>
                    </tr>
                `);
                
                console.log(agendamento.status);
                switch(agendamento.status){
                    case "AGENDADO":
                        agendado++;
                        break;
                    case "CONCLUIDO":
                        concluido++;
                        break;
                    case "CANCELADO":
                        cancelado++;
                        break;
                }
                
            });
            $("#numAgendados").text(agendado);
            $("#numCancelados").text(cancelado);
            $("#numConcluidos").text(concluido);
        },
        error:function(erro){
            console.log(erro.responseText);
                console.log(erro.responseJSON);
                alert("Erro: "+ erro.status + "\n" + erro.responseText);
        }
    })
    }
    buscaAgenda();
    
    
    $("#data").on("input", function () {
        let valor = $(this).val().replace(/\D/g, "");

        valor = valor.replace(/^(\d{2})(\d)/, "$1/$2");
        valor = valor.replace(/^(\d{2})\/(\d{2})(\d)/, "$1/$2/$3");
        $(this).val(valor);

        $("#bTodosAgendamentos").empty();

        const pesquisa = $(this).val().trim();
        const filtrados = list.filter(agendamento => {
            const [ano, mes, dia] = agendamento.data.split("-");
            const dataFormatada = `${dia}/${mes}/${ano}`;
            return dataFormatada.includes(pesquisa);
        });

        filtrados.forEach(agendamento=>{
            const [ano, mes, dia] = agendamento.data.split("-");
            const formata = `${dia}/${mes}`;
            $("#bTodosAgendamentos").append(`
                <tr data-id="${agendamento.id}">
                <td>${agendamento.cliente.nome}</td>
                <td>${formata}</td>
                <td>${agendamento.horario.substring(0,5)}</td>
                <td>${agendamento.servico?.nome||""}</td>
                <td>${agendamento.status}</td>
                <td>
                    <button class="btn btn-warning btnConcluido">concluido</button>
                    <button class="btn btn-danger btnCancela">cancelar</button>
                </td>
                </tr>
            `);
        })
    });
    $(document).on("click", ".btnConcluido", function(){
    Swal.fire({
    title: "Marcar como concluido?",
    text: "Essa ação não poderá ser desfeita.",
    icon: "warning",
    showCancelButton: true,
    confirmButtonText: "concluido!",
    cancelButtonText: "Cancelar",
    confirmButtonColor: "rgb(51, 145, 221)"
    }).then((result) => {
    if (result.isConfirmed) {
        const id = $(this).closest("tr").attr("data-id");
        console.log(id);
        $.ajax({
            url:"/agendamentoConcluido",
            method:"POST",
            contentType:"application/json",
            data: JSON.stringify(id),
            success: function(){
                buscaAgenda();
                Swal.fire({
                    toast: true,
                    position: "top-end",
                    icon: "success",
                    title: "Agendamento concluido!",
                    showConfirmButton: false,
                    timer: 3000,
                    timerProgressBar: true
                });
            },
            error: function(erro){
                Swal.fire({
                    title: "Ops!",
                    text: erro.responseJSON?.mensagem || "Não foi possivel fazer a solicitação.",
                    icon: "error",
                    confirmButtonText: "Entendi"
                });
            }
        })
    }
    });
    })
    $(document).on("click", ".btnCancela", function(){
    Swal.fire({
    title: "Marcar cancelar agendamento?",
    text: "Essa ação não poderá ser desfeita.",
    icon: "warning",
    showCancelButton: true,
    confirmButtonText: "Confirmar!",
    cancelButtonText: "Cancelar",
    confirmButtonColor: "rgb(221, 51, 51)"
    }).then((result) => {
    if (result.isConfirmed) {
        const id = $(this).closest("tr").attr("data-id");
        console.log(id);
        $.ajax({
            url:"/agendamentoCancelado",
            method:"POST",
            contentType:"application/json",
            data: JSON.stringify(id),
            success: function(){
                buscaAgenda();
                Swal.fire({
                    toast: true,
                    position: "top-end",
                    icon: "success",
                    title: "Agendamento cancelado!",
                    showConfirmButton: false,
                    timer: 3000,
                    timerProgressBar: true
                });
            },
            error: function(erro){
                Swal.fire({
                    title: "Ops!",
                    text: erro.responseJSON?.mensagem || "Não foi possivel fazer a solicitação.",
                    icon: "error",
                    confirmButtonText: "Entendi"
                });
            }
        })
    }
    });
    })
})