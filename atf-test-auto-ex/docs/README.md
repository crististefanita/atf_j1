# AutoEx — Documentație

## Pe scurt

Alege contractul necesar; regulile aplicației rămân la acest consumator.

[Prezentarea modulului](../README.md)

| Ghid | Contract |
|---|---|
| [Execuție și responsabilități](execution/README.md) | Responsabilitățile surselor, configurare, identitatea lansării și selecția testelor. |
| [Parcursuri și sincronizare](journeys/README.md) | Tranziții de pagină, ciclul contului, observații cauzale și condiții de business. |
| [Contracte API](api/README.md) | Cereri, valori așteptate independente, corelare și acceptanță API. |
| [Dovezi și publicare](reporting/README.md) | Responsabilitatea Extent, dovezi expandabile, capturi și căile de ieșire. |

```mermaid
flowchart LR
  Overview["Prezentare"] -->|selectează| Run["Execuție"]
  Overview -->|urmărește| Journey["Parcursuri"]
  Overview -->|verifică| Api["API"]
  Overview -->|auditează| Evidence["Extent"]
```

<details>
<summary>Legendă — responsabilitatea contractelor</summary>

- Săgețile selectează documentația; nu impun o ordine de execuție. Fiecare ghid păstrează sursele, configurarea, acceptanța și limitele dovezilor relevante.

</details>
