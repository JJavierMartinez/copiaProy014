create table coche (
        id bigint not null,
        plaza_actual_id bigint unique,
        plaza_asignada_id bigint unique,
        marca varchar(255),
        matricula varchar(255),
        modelo varchar(255),
        primary key (id)
    );

create table multa (
        fecha date,
        monto float(53) not null,
        numero_de_dias integer not null,
        coche_id bigint not null,
        id bigint not null,
        primary key (id)
    );

create table plaza (
        disponible boolean not null,
        coche_id bigint unique,
        id bigint not null,
        descripcion varchar(255),
        ubicacion varchar(255),
        primary key (id)
    );

alter table if exists coche 
       add constraint FK10g7x9guimjvyd5g7qrobjiw 
       foreign key (plaza_actual_id) 
       references plaza (id);

alter table if exists coche 
       add constraint FK10g7x9guimjvyd5g7qrobjiw 
       foreign key (plaza_actual_id) 
       references plaza (id);

       alter table if exists multa 
       add constraint FKg4umidcgcbsax6t8urvuv674f 
       foreign key (coche_id) 
       references coche (id);
