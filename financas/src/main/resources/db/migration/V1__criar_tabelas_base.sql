create table usuario (
    id          bigint generated always as identity primary key,
    email       varchar(255) not null unique,
    senha_hash  varchar(255) not null,
    criado_em   timestamptz  not null default now(),
    constraint usuario_email_minusculo check (email = lower(email))
);

create table conta (
    id                  bigint        generated always as identity primary key,
    usuario_id          bigint        not null references usuario (id),
    nome                varchar(100)  not null,
    tipo                varchar(20)   not null,
    saldo_inicial       numeric(15,2) not null default 0,
    data_saldo_inicial  date          not null,
    ativa               boolean       not null default true,
    constraint conta_tipo_valido check (tipo in ('corrente', 'caixinha', 'investimento')),
    constraint conta_nome_unico_por_usuario unique (usuario_id, nome)
);

create table categoria (
    id          bigint       generated always as identity primary key,
    usuario_id  bigint       not null references usuario (id),
    nome        varchar(100) not null,
    natureza    varchar(10)  not null,
    ativa       boolean      not null default true,
    constraint categoria_natureza_valida check (natureza in ('fixa', 'variavel')),
    constraint categoria_nome_unico_por_usuario unique (usuario_id, nome)
);

create table lancamento (
    id              bigint        generated always as identity primary key,
    usuario_id      bigint        not null references usuario (id),
    conta_id        bigint        not null references conta (id),
    categoria_id    bigint        not null references categoria (id),
    tipo            varchar(20)   not null,
    valor           numeric(15,2) not null,
    data_lancamento date          not null,
    descricao       varchar(255),
    criado_em       timestamptz   not null default now(),
    constraint lancamento_tipo_valido check (tipo in ('receita', 'despesa')),
    constraint lancamento_valor_positivo check (valor > 0)
);
