$(document).ready(() => {
    let listaAgendamento;
    let listaProfissionais;
    let listaClientes;
    let listaServicos;
    function buscaDados() {
        $.ajax({
            url: "/dadosGestao",
            method: "GET",
            success: function (data) {
                listaAgendamento = data.agendamentos;
                preencheAgendamentos(listaAgendamento);
                listaProfissionais = data.profissionais;
                preencheProfissionais(listaProfissionais);
                listaClientes = data.clientes;
                preencheClientes(listaClientes);
                listaServicos = data.servicos;
                preencheServicos(listaServicos);
            },
            error: function (erro) {
                console.log(erro.message);
            }
        })
    }
    function preencheAgendamentos(agenda) {
        let cardAgenda = 0;
        $("#bAgendamentos").empty();
        agenda.forEach(agendamento => {
            cardAgenda++;
            const [ano, mes, dia] = agendamento.data.split("-");
            const formata = `${dia}/${mes}`;
            const servico = agendamento.servico? agendamento.servico.nome : null;
            $("#bAgendamentos").append(`
                    <tr data-id="${agendamento.id}" data-tipo="agendamento">
                    <td>${agendamento.profissional.nome}</td>
                    <td>${agendamento.cliente.nome}</td>
                    <td>${formata}</td>
                    <td>${agendamento.horario.substring(0, 5)}</td>
                    <td>${servico}</td>
                    <td>${agendamento.status}</td>
                    <td>
                        <button class="btn btn-warning btnEditar">Editar</button>
                        <button class="btn btn-danger btnExcluir">Excluir</button>
                    </td>
                    </tr>
                `);
        });
        $("#numAgendamentos").text(cardAgenda);
    }
    function preencheProfissionais(profissionais){
        let cardProfissional = 0;
        $("#bProfissionais").empty();
        $("#profAgenda").empty();
        profissionais.forEach(profissional => {
            cardProfissional++;
            valor = profissional.telefone.replace(/\D/g, "");
            valor = valor.replace(/^(\d{2})(\d)/, "($1) $2");
            valor = valor.replace(/(\d{5})(\d)/, "$1-$2");
            const inicio = profissional.inicio.substring(0, 5);
            const pausa = profissional.pausa.substring(0, 5);
            const [h,m,s] = profissional.pausa.split(":").map(Number);
            const data = new Date();
            data.setHours(h + 1, m, s);
            const fimPausa = data.toTimeString().substring(0, 5);
            const fim = profissional.fim.substring(0, 5);
            const horario = inicio + " - " + pausa + "<br>" + fimPausa + " - " + fim;
            
            $("#bProfissionais").append(`
                <tr data-id="${profissional.id}" data-tipo="profissional">
                <td>${profissional.nome}</td>
                <td>${profissional.email}<br>${valor}</td>
                <td>${profissional.cargo}</td>
                <td>${horario}</td>
                <td>
                    <button class="btn btn-warning btnEditar">Editar</button>
                    <button class="btn btn-danger btnExcluir">Excluir</button>
                </td>
                </tr>
                `);
            $("#profAgenda").append(`
                <option value=${profissional.id}>${profissional.nome}</option>
            `);
        })
        
        $("#numProfissionais").text(cardProfissional);
    }
    function preencheClientes(clientes){
        let cardCliente = 0;
        $("#bClientes").empty();
        $("#clienteAgenda").empty();
        clientes.forEach(cliente => {
            cardCliente++;
            valor = cliente.telefone.replace(/\D/g, "");
            valor = valor.replace(/^(\d{2})(\d)/, "($1) $2");
            valor = valor.replace(/(\d{5})(\d)/, "$1-$2");
            $("#bClientes").append(`
                <tr data-id="${cliente.id}" data-tipo="cliente">
                <td>${cliente.nome}</td>
                <td>${cliente.email}<br>${valor}</td>
                <td>
                    <button class="btn btn-warning btnEditar">Editar</button>
                    <button class="btn btn-danger btnExcluir">Excluir</button>
                </td>
                </tr>
                `);
            $("#clienteAgenda").append(`
                <option value=${cliente.id}>${cliente.nome}</option>
                `);
        })
        $("#numClientes").text(cardCliente);
    }
    function preencheServicos(servicos){
        let cardServicos = 0;
        $("#bServicos").empty();
        $("#servicoAgenda").empty();
        servicos.forEach(servico => {
            cardServicos++;
            $("#bServicos").append(`
                <tr data-id ="${servico.id}" data-tipo="servico">
                <td>${servico.nome}</td>
                <td>${servico.descricao}</td>
                <td>${servico.preco}</td>
                <td>
                    <button class="btn btn-warning btnEditar">Editar</button>
                    <button class="btn btn-danger btnExcluir">Excluir</button>
                </td>
                </tr>
                `);
            $("#servicoAgenda").append(`
                <option value=${servico.id}>${servico.nome}</option>
                `);
        })
        $("#numServicos").text(cardServicos);
    }

    buscaDados();
    $(document).on("click", ".btnExcluir", function(){
        const tipo = $(this).closest("tr").attr("data-tipo");
        let text;
        switch(tipo){
            case "agendamento":
                text = "O agendamento será excluido";
                break;
            case "profissional":
                text = "Atenção, excluir profissional também irá excluir agendamentos vinculados e seu respectivo login";
                break;
            case "cliente":
                text = "Atenção, excluir cliente também irá excluir agendamentos vinculados e seu respectivo login";
                break;
            case "servico":
                text = "Atenção, excluir serviço também irá excluir agendamentos vinculados";
                break;
        }
        Swal.fire({
        title: "Deseja Realmente excluir?",
        text: text,
        icon: "warning",
        showCancelButton: true,
        confirmButtonText: "Excluir!",
        cancelButtonText: "Cancelar",
        confirmButtonColor: "rgb(230, 46, 46)"
        }).then((result) => {
            if (result.isConfirmed) {
                const id = $(this).closest("tr").attr("data-id");
                const dados = {
                    tipo : tipo,
                    id : id
                }
                excluir(dados);
            }
        })
    })
    function excluir(dados){
        $(".cancela").trigger("click");
        $.ajax({
            url: "/excluir",
            method: "POST",
            contentType: "application/json",
            data: JSON.stringify(dados),
            success: function(){
                buscaDados();
                Swal.fire({
                    toast: true,
                    position: "top-end",
                    icon: "success",
                    title: "Excluido!",
                    showConfirmButton: false,
                    timer: 3000,
                    timerProgressBar: true
                });
            },
            error: function(erro){
                Swal.fire({
                    title: "Ops!",
                    text: erro.responseJSON?.mensagem || "Não foi possivel excluir.",
                    icon: "error",
                    confirmButtonText: "Entendi"
                });
            }
        })
    }
    $("#adicionarAgendamento").on("click", ()=>{
        preencheHorario(Number($("#profAgenda").val()));
        $("form").addClass("oculto");
        $("#formAgendamento").removeClass("oculto");
    })
    $("#adicionarProfissional").on("click", ()=>{
        $("form").addClass("oculto");
        $("#formProfissional").removeClass("oculto");
    })
    $("#adicionarCliente").on("click", ()=>{
        $("form").addClass("oculto");
        $("#formClientes").removeClass("oculto");
    })
    $("#adicionarServico").on("click", ()=>{
        $("form").addClass("oculto");
        $("#formServico").removeClass("oculto");
    })
    $(".cancela").on("click", function(){
        const form = $(this).closest("form");
        form.get(0).reset();
        form.addClass("oculto");
        $(".login").addClass("oculto");
    })
    $(".data").on("input", function(){
        let valor = $(this).val().replace(/\D/g, "");
        valor = valor.replace(/^(\d{2})(\d)/, "$1/$2");
        valor = valor.replace(/^(\d{2})\/(\d{2})(\d)/, "$1/$2/$3");
        $(this).val(valor);
    })
    $(".hora").on("input", function(){
        let valor = $(this).val().replace(/\D/g, "").substring(0, 4);
        if (valor.length > 2) {
            valor = valor.replace(/^(\d{2})(\d{1,2})$/, "$1:$2");
        }
        $(this).val(valor);
    })
    $(".telefone").on("input", function(){
        let valor = $(this).val().replace(/\D/g, "").substring(0, 11);
        valor = valor.replace(/^(\d{2})(\d)/, "($1) $2");
        valor = valor.replace(/(\d{5})(\d)/, "$1-$2");
        $(this).val(valor);
    })
    $(".valor").on("input", function(){
        let valor = $(this).val().replace(/\D/g, "");
        valor = (Number(valor) / 100).toFixed(2);
        valor.replace(".", ",").replace(/\B(?=(\d{3})+(?!\d))/g, ".");
        $(this).val(valor);
    })
    $("#profAgenda").on("change", function(){
        const id = Number($(this).val());
        preencheHorario(id);
    })
    function preencheHorario(id){
        $("#hora").empty();
        let profissional = listaProfissionais.find(profissional=>(profissional.id === id));
        for(let i = profissional.inicio.substring(0,2); i < profissional.fim.substring(0,2); i++){
            if(i !== profissional.pausa.substring(0,2)){
                $("#hora").append(`<option value =${i}:00:00>${i}:00</option>`)
            }
        }
    }
    $(document).on("click", ".btnEditar", function(){
        const tipo = $(this).closest("tr").attr("data-tipo");
        const id = $(this).closest("tr").attr("data-id");
        switch(tipo){
            case "agendamento":
                const agendamento = listaAgendamento.find(agendamento=>(agendamento.id === Number(id)));
                editaAgendamento(agendamento);
                break;
            case "profissional":
                const profissional = listaProfissionais.find(profissional=>(profissional.id === Number(id)));
                editaProfissional(profissional);
                break;
            case "cliente":
                const cliente = listaClientes.find(cliente=>(cliente.id === Number(id)));
                editaCliente(cliente);
                break;
            case "servico":
                const servico = listaServicos.find(servico=>(servico.id === Number(id)));
                editaServico(servico);
                break;
        }
    })
    function editaAgendamento(agendamento){
        const form = $("#idAgenda").closest("form");
        form.get(0).reset();
        $("form").addClass("oculto");
        form.removeClass("oculto");
        $("#idAgenda").val(agendamento.id);
        $("#profAgenda").val(agendamento.profissional.id);
        $("#clienteAgenda").val(agendamento.cliente.id);
        $("#servicoAgenda").val(agendamento.servico?.id || "null");
        const [ano, mes, dia] = agendamento.data.split("-");
        const formata = `${dia}/${mes}/${ano}`;
        $("#data").val(formata);
        preencheHorario(agendamento.profissional.id);
        $("#hora").val(agendamento.horario);
        $("#status").val(agendamento.status);
    }
    function editaProfissional(profissional){
        const form = $("#idProfissional").closest("form");
        form.get(0).reset();
        $("form").addClass("oculto");
        form.removeClass("oculto");
        $("#idProfissional").val(profissional.id);
        $("#nomeProf").val(profissional.nome);
        $("#emailProf").val(profissional.email);
        $("#telProf").val(profissional.telefone);
        $("#cargoProf").val(profissional.cargo || null);
        $("#inicioProf").val(profissional.inicio.substring(0, 5));
        $("#pausaProf").val(profissional.pausa.substring(0, 5));
        $("#fimProf").val(profissional.fim.substring(0,5));
    }
    function editaCliente(cliente){
        const form = $("#idCliente").closest("form");
        form.get(0).reset();
        $("form").addClass("oculto");
        form.removeClass("oculto");
        $("#idCliente").val(cliente.id);
        $("#nomeCliente").val(cliente.nome);
        $("#emailCliente").val(cliente.email);
        $("#telCliente").val(cliente.telefone);
    }
    function editaServico(servico){
        const form = $("#idServico").closest("form");
        form.get(0).reset();
        $("form").addClass("oculto");
        form.removeClass("oculto");
        $("#idServico").val(servico.id);
        $("#nomeServico").val(servico.nome);
        $("#descricaoServico").val(servico.descricao || null);
        $("#valServico").val(servico.preco || null);
    }
    $("#formAgendamento").on("submit", function(e){
        e.preventDefault();

        const form = $(this);

        const [dia, mes, ano] = $("#data").val().split("/");
        const newAno = ano || new Date().getFullYear();
        const formata = `${newAno}-${mes}-${dia}`;
        const agendamento = {
            id : $("#idAgenda").val() || null,
            profissional : listaProfissionais.find(profissional=>(profissional.id === Number($("#profAgenda").val()))),
            cliente : listaClientes.find(cliente=>(cliente.id === Number($("#clienteAgenda").val()))),
            servico : listaServicos.find(servico=>(servico.id === Number($("#servicoAgenda").val()))) || null,
            data : formata,
            horario : $("#hora").val(),
            status : $("#status").val()
        }
        console.log(agendamento.id, agendamento.profissional.id, agendamento.cliente.id);
        const metodo = agendamento.id? "PUT": "POST";
        $.ajax({
            url: "/salvaAgendamento",
            method: metodo,
            contentType: "application/json",
            data: JSON.stringify(agendamento),
            success: function(){
                form[0].reset();
                form.addClass("oculto");
                buscaDados();
                Swal.fire({
                    toast: true,
                    position: "top-end",
                    icon: "success",
                    title: "Profissional Salvo!",
                    showConfirmButton: false,
                    timer: 3000,
                    timerProgressBar: true
                });
            },
            error: function(erro){
                Swal.fire({
                    title: "Ops!",
                    text: erro.responseJSON?.mensagem || "Não foi possivel Salvar.",
                    icon: "error",
                    confirmButtonText: "Entendi"
                });
            }
        })
    })
    let profissional;
    $("#formProfissional").on("submit", function(e){
        e.preventDefault();
        profissional = {
                id: Number($("#idProfissional").val())||null,
                nome: $("#nomeProf").val(),
                email: $("#emailProf").val(),
                telefone: $("#telProf").val(),
                cargo: $("#cargoProf").val(),
                inicio: $("#inicioProf").val(),
                pausa: $("#pausaProf").val(),
                fim: $("#fimProf").val()
            }
        usuario = {
            login: $("#loginProf").val(),
            senha: $("#senhaProf").val()
        }
        if(profissional.id === null){
            if(!usuario.login){
                $("#usuarioProf").removeClass("oculto");
            }else{
                const metodo = "POST";
            dados ={
                profissional,
                usuario
            }
                salvaProfissional(metodo,dados);
            }
        }else{
            const metodo = "PUT";
            salvaProfissional(metodo,profissional);
        }
    })
    function salvaProfissional(metodo, dados){
        $.ajax({
            url: "/salvaProfissional",
            method: metodo,
            contentType: "application/json",
            data: JSON.stringify(dados),
            success: function(){
                const form = $("#formProfissional");
                form[0].reset();
                form.addClass("oculto");
                $("#usuarioProf").addClass("oculto");
                buscaDados();
                Swal.fire({
                    toast: true,
                    position: "top-end",
                    icon: "success",
                    title: "Profissional Salvo!",
                    showConfirmButton: false,
                    timer: 3000,
                    timerProgressBar: true
                });
            },
            error: function(erro){
                Swal.fire({
                    title: "Ops!",
                    text: erro.responseJSON?.mensagem || "Não foi possivel Salvar.",
                    icon: "error",
                    confirmButtonText: "Entendi"
                });
            }
        })
    }
    $("#formClientes").on("submit", function(e){
        e.preventDefault();

        cliente = {
            id : Number($("#idCliente").val()) || null,
            nome : $("#nomeCliente").val(),
            email : $("#emailCliente").val(),
            telefone : $("#telCliente").val()
        }
        usuario = {
            login : $("#loginCliente").val(),
            senha : $("#senhaCliente").val()
        }
        if(cliente.id === null){
            if(!usuario.login){
                $("#usuarioCliente").removeClass("oculto");
            }else{
                const metodo = "POST";
                const dados = {
                    cliente,
                    usuario
                };
                salvaCliente(metodo,dados);
            }
        }else{
            const metodo = "PUT";
            salvaCliente(metodo, cliente);
        }
    })
    function salvaCliente(metodo, dados){
        $.ajax({
            url: "/salvaCliente",
            method: metodo,
            contentType: "application/json",
            data: JSON.stringify(dados),
            success: function(){
                const form = $("#formClientes");
                form[0].reset();
                form.addClass("oculto");
                $("#usuarioCliente").addClass("oculto");
                buscaDados();
                Swal.fire({
                    toast: true,
                    position: "top-end",
                    icon: "success",
                    title: "Cliente Salvo!",
                    showConfirmButton: false,
                    timer: 3000,
                    timerProgressBar: true
                });
            },
            error: function(erro){
                Swal.fire({
                    title: "Ops!",
                    text: erro.responseJSON?.mensagem || "Não foi possivel Salvar.",
                    icon: "error",
                    confirmButtonText: "Entendi"
                });
            }
        })
    }
    $("#formServico").on("submit", function(e){
        e.preventDefault();
        servico = {
            id : Number($("#idServico").val()) || null,
            nome : $("#nomeServico").val(),
            descricao : $("#descricaoServico").val() || null,
            preco : $("#valServico").val() || null
        }
        if(!servico.id){
            const metodo = "POST";
            salvaServico(metodo, servico);
        }else{
            const metodo = "PUT";
            salvaServico(metodo, servico);
        }
    })
    function salvaServico(metodo, servico){
        $.ajax({
            url : "/salvaServico",
            method : metodo,
            contentType : "application/json",
            data : JSON.stringify(servico),
            success: function(){
                const form = $("#formServico");
                form[0].reset();
                form.addClass("oculto");
                buscaDados();
                Swal.fire({
                    toast: true,
                    position: "top-end",
                    icon: "success",
                    title: "Serviço Salvo!",
                    showConfirmButton: false,
                    timer: 3000,
                    timerProgressBar: true
                });
            },
            error: function(erro){
                Swal.fire({
                    title: "Ops!",
                    text: erro.responseJSON?.mensagem || "Não foi possivel Salvar.",
                    icon: "error",
                    confirmButtonText: "Entendi"
                });
            }
        })
    }
})