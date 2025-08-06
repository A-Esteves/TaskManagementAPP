drop table if exists BOARD cascade ;
create table BOARD(
                      boardId serial,
                      name varchar PRIMARY KEY,
                      description varchar NOT NULL
);


drop table if exists USERS cascade;
create table USERS(
                      userId serial,
                      nameUser varchar NOT NULL,
                      email varchar PRIMARY KEY,
                      token varchar NOT NULL,
                      password varchar NOT NULL
);


drop table if exists BOARDSandUSERS cascade ;
create table BOARDSandUSERS(
                               email varchar,
                               boardName varchar,
                               PRIMARY KEY (email,boardName),
                               foreign key (email) references USERS (email) ON DELETE CASCADE ,
                               foreign key (boardName) references BOARD (name) ON DELETE CASCADE
);

drop table if exists LIST cascade ;
create table LIST(
                     listId serial PRIMARY KEY,
                     name varchar NOT NULL,
                     boardName varchar NOT NULL,
                     foreign key (boardName) references BOARD (name) ON DELETE CASCADE
);


drop table if exists CARD cascade ;
create table CARD(
                     cardId serial PRIMARY KEY,
                     name varchar NOT NULL,
                     creationDate timestamp NOT NULL,
                     conclusionDate timestamp NULL ,
                     description varchar NOT NULL,
                     listId int,
                     listIndex int NOT NULL,
                     boardname varchar,
                     archived boolean NOT NULL ,
                     foreign key (boardname) references BOARD (name) ON DELETE CASCADE,
                     foreign key (listId) references LIST (listId) ON DELETE CASCADE

);






