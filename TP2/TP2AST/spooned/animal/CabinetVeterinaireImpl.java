package animal;
public class CabinetVeterinaireImpl extends java.rmi.server.UnicastRemoteObject implements animal.ICabinetVeterinaire {
    private static final long serialVersionUID = 1L;

    private java.util.List<animal.IAnimal> listeAnimaux;

    private final int[] seuils = new int[]{ 100, 500, 1000 };

    // CONSTRUCTEUR
    public CabinetVeterinaireImpl() throws java.rmi.RemoteException {
        this.listeAnimaux = new java.util.ArrayList<>();// Initialisation de la liste des animaux

    }

    // Méthode pour rechercher un animal par son nom
    @java.lang.Override
    public animal.IAnimal rechercherAnimalParNom(java.lang.String nom) throws java.rmi.RemoteException {
        for (IAnimal animal : listeAnimaux) {
            if (animal.getNom().equalsIgnoreCase(nom)) {
                return animal;
            }
        }
        return null;
    }

    // Méthode pour ajouter un animal au Cabinet - Patient
    @java.lang.Override
    public void ajouterAnimal(IAnimal animal) throws java.rmi.RemoteException {
        this.listeAnimaux.add(animal);
    }

    // Méthode pour obtenir la liste de tous les animaux
    @java.lang.Override
    public java.util.List<animal.IAnimal> getListeAnimaux() throws java.rmi.RemoteException {
        return listeAnimaux;
    }

    // Méthode pour vérifier le seuil
    public void verifierSeuilAlerte() throws java.rmi.RemoteException {
        int nbPatients = this.listeAnimaux.size();
        int[] seuils = new int[]{ 100, 500, 1000 };
        for (int seuil : seuils) {
            if (nbPatients == seuil) {
                java.lang.System.out.println(("Alerte : Le cabinet vétérinaire a atteint le seuil de " + seuil) + "patients.");
            }
        }
    }
}
