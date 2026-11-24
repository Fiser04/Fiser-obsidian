zaklady z databazi

![[Pasted image 20261001133901.png]]
- ta samotna relationship je soucast
	- proste asociacni tabulka


- journals
	- proste log kterej zapisuje co se s cim deje v pameti ram (kde je taky "pages" - proste kde co je ulozeny)
	- *read 30, write 20, ...*
	- dela se checkpoit kde vime ze zapisujeme, zaciname zase checkpointem ale na to co nebylo commitnuty tak na to jebem, protoze mu neprislo ze se commit povedlo a chuj to zkusi znovu
	- je u prdele kam to ukladame
		- je to maly, staci maly ssd

- cap
	- partition tolerance
		- proste kdyz ti chcipne jeden server tak jses v klidu a neni problem
	- strong consistency
		- poslu vsem update a cekam na jejich odpoved, dokud neprijde cekam
	- availability
		- vzdy bude system pristupny/odchozi
	- nejde mit vse, protoze se navzajem vylucuji


![[Pasted image 20261112143117.png]]

![[Pasted image 20261112160707.png]]