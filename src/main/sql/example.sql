

insert into users values ( default , 'name', 'email@email','68e9d277-25ac-41eb-83e5-743a3df048bb','password');

insert into BOARD values ( default , 'LS_Board', 'Tasks for LS');
insert into BOARD values ( default , 'CD_Board', 'Tasks for CD');

insert into boardsandusers values ( 'email@email' , 'CD_Board' );
insert into boardsandusers values ( 'email@email' , 'LS_Board' );

insert into list values ( default , 'pahse 1 CD', 'CD_Board');
insert into list values ( default , 'pahse 2 CD', 'CD_Board');
insert into list values ( default , 'pahse 1 LS', 'LS_Board');
insert into list values ( default , 'pahse 2 LS', 'LS_Board');


insert into card values ( default , 'C', '2020-03-18',NULL,'exercice 1',1,1);
insert into card values ( default , 'Python', '2020-03-18',NULL,'exercise 2',1,2);
insert into card values ( default , 'Board creation', '2020-03-18',NULL,'Create a Board',3,1);
insert into card values ( default , 'User creation', '2020-03-18',NULL,'Create a User',4,1);

insert into card values ( default , 'teste card', '2020-03-18',NULL,'move card',2,1);

insert into card values ( default , 'teste card', '2020-03-18',NULL,'move card',NULL,10,'board 1' , True);
insert into card values ( default , 'teste card1', '2020-03-18',NULL,'move card',1,10,'board 1' , False);
insert into card values ( default , 'teste card2', '2020-03-18',NULL,'move card',NULL,10,'board 1' , True);
insert into card values ( default , 'teste card3', '2020-03-18',NULL,'move card',1,10,'board 1' , false);









