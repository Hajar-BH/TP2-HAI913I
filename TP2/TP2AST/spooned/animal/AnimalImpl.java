package animal;
// Implementation de l'interface Animal
public class AnimalImpl extends java.rmi.server.UnicastRemoteObject implements animal.IAnimal {
    private java.lang.String nom;

    private java.lang.String nomDuMaitre;

    private java.lang.String race;

    // private String espece;
    private animal.Espece espece;

    private animal.IDossierDeSuivi dossierDeSuivi;

    // Constructeur
    // public AnimalImpl (String nom, String nomDuMaitre, String race, String espece) throws RemoteException {
    public AnimalImpl(java.lang.String nom, java.lang.String nomDuMaitre, java.lang.String race, java.lang.String especeNom, int dureeDeVieMoyenne) throws java.rmi.RemoteException {
        this.nom = nom;
        this.nomDuMaitre = nomDuMaitre;
        this.race = race;
        this.espece = new animal.Espece(especeNom, dureeDeVieMoyenne);
        this.dossierDeSuivi = new animal.DossierDeSuiviImpl("Vaccination à jour, prochaine consultation prévue après 6 mois.");
    }

    // Méthodes pour obtenir les informations de l'Animal
    public java.lang.String getNom() throws java.rmi.RemoteException {
        return this.nom;
    }

    public java.lang.String getNomDuMaitre() throws java.rmi.RemoteException {
        return this.nomDuMaitre;
    }

    public java.lang.String getRace() throws java.rmi.RemoteException {
        return this.race;
    }

    @java.lang.Override
    public animal.Espece getEspece() throws java.rmi.RemoteException {
        return this.espece;
    }

    public java.lang.String getNomEspece() throws java.rmi.RemoteException {
        return this.espece.getNomEspece();
    }

    public int getDureeDeMoyenneVie() throws java.rmi.RemoteException {
        return this.espece.getDureeDeVieMoyenne();
    }

    public java.lang.String getNomComplet() throws java.rmi.RemoteException {
        return ((((((((("Nom complet de l'animal : " + nom) + ", ") + nomDuMaitre) + ", ") + race) + ", ") + espece.getNomEspece()) + ", Durée de vie moyenne : ") + espece.getDureeDeVieMoyenne()) + " ans";
    }

    @java.lang.Override
    public void afficherNomComplet() throws java.rmi.RemoteException {
        java.lang.System.out.println(getNomComplet());
    }

    public animal.IDossierDeSuivi getDossierDeSuivi() throws java.rmi.RemoteException {
        return this.dossierDeSuivi;
    }

    public void setDossierDeSuivi(animal.IDossierDeSuivi dossier) throws java.rmi.RemoteException {
        this.dossierDeSuivi = dossier;
    }
}
