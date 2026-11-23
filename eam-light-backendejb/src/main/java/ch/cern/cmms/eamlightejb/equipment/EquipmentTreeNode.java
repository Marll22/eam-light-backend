package ch.cern.cmms.eamlightejb.equipment;

import java.io.Serializable;
import java.util.List;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedNativeQueries;
import javax.persistence.NamedNativeQuery;
import javax.persistence.Transient;

/**
 * Tree Node for Equipment Structure
 */
@Entity
@NamedNativeQueries({
    @NamedNativeQuery(name = EquipmentTreeNode.GET_TREE_ASBMGR,
            query = "select id as id, name as name, null as parent from ASBMGR.C_NODES " +
                    " where id = :equipment " +
                    " union " +
                    " select id2 as id, childnode.name as name, id1 as parent from ASBMGR.C_NOD_STR " +
                    " left join ASBMGR.C_NODES childnode on childnode.id = id2 " +
                    " where id1 = :equipment ",
            resultClass = EquipmentTreeNode.class),
    @NamedNativeQuery(name = EquipmentTreeNode.GET_TREE,
            query = "SELECT * FROM ( " +
            "    SELECT obj_code AS ID, NULL AS PARENT, obj_desc AS NAME, obj_obrtype AS TYPE, " +
            "           0 AS TREELEVEL, 0 AS SEQUENCE, NULL AS STC_PARENTRTYPE, '-' AS HAS_CHILDREN " +
            "    FROM r5objects WHERE obj_code = :equipment " +
            "    UNION ALL " +
            "    SELECT id AS ID, parent AS PARENT, name AS NAME, type AS TYPE, " +
            "           1 AS TREELEVEL, MIN(sequence) AS SEQUENCE, stc_parentrtype AS STC_PARENTRTYPE, " +
            "           CASE WHEN EXISTS (SELECT 1 FROM r5structures c WHERE c.stc_parent = id AND c.stc_childtype IN ('P', 'A', 'S', 'L', 'LOT', 'PART', 'R')) " +
            "                  OR EXISTS (SELECT 1 FROM CERN_VW_EQP_PARTS p WHERE p.main_equipment = id AND p.placeholder01 = '+') " +
            "                THEN '+' ELSE '-' END AS HAS_CHILDREN " +
            "    FROM ( " +
            "        SELECT s.stc_child AS id, s.stc_parent AS parent, o.obj_desc AS name, " +
            "               CASE WHEN s.stc_childtype = 'R' THEN 'R' ELSE s.stc_childrtype END AS type, " +
            "               s.stc_sequence AS sequence, s.stc_parentrtype " +
            "        FROM r5structures s " +
            "             INNER JOIN r5objects o ON o.obj_code = s.stc_child AND o.obj_notused = '-' " +
            "        WHERE s.stc_parent = :equipment " +
            "          AND s.stc_childtype IN ('P', 'A', 'S', 'L', 'LOT', 'PART', 'R') " +
            "    ) " +
            "    GROUP BY id, parent, name, type, stc_parentrtype " +
            "    UNION ALL " +
            "    SELECT p.part || ' - ' || p.lot AS ID, p.main_equipment AS PARENT, p.description AS NAME, p.placeholder02 AS TYPE, " +
            "           1 AS TREELEVEL, NULL AS SEQUENCE, NULL AS STC_PARENTRTYPE, '-' AS HAS_CHILDREN " +
            "    FROM CERN_VW_EQP_PARTS p " +
            "    WHERE p.placeholder01 = '+' AND p.main_equipment = :equipment " +
            "    GROUP BY p.part || ' - ' || p.lot, p.main_equipment, p.description, p.placeholder02 " +
            "    UNION ALL " +
            "    SELECT e.evt_udfchar28 || ' - ' || e.evt_udfchar29 AS ID, " +
            "           e.evt_udfchar12 || ' - ' || e.evt_udfchar16 AS PARENT, " +
            "           CASE WHEN trim(BOTH FROM upper(chp.PAR_DESC)) = trim(BOTH FROM upper(l.lot_desc)) THEN chp.PAR_DESC " +
            "                ELSE chp.PAR_DESC || ', ' || l.lot_desc END AS NAME, " +
            "           'LOT' AS TYPE, 2 AS TREELEVEL, NULL AS SEQUENCE, NULL AS STC_PARENTRTYPE, '-' AS HAS_CHILDREN " +
            "    FROM r5events e " +
            "         INNER JOIN r5lots l ON l.lot_code = e.evt_udfchar29 " +
            "         INNER JOIN r5parts chp ON chp.par_code = e.evt_udfchar28 " +
            "         INNER JOIN r5parts pp ON pp.par_code = e.evt_udfchar12 " +
            "         INNER JOIN CERN_VW_EQP_PARTS p ON p.part || ' - ' || p.lot = e.evt_udfchar12 || ' - ' || e.evt_udfchar16 AND p.placeholder01 = '+' " +
            "    WHERE e.evt_org = '*' AND e.evt_class = 'BATCH' AND chp.par_udfchkbox02 = '+' " +
            "      AND p.main_equipment = :equipment " +
            "    GROUP BY e.evt_udfchar28 || ' - ' || e.evt_udfchar29, e.evt_udfchar12 || ' - ' || e.evt_udfchar16, " +
            "             CASE WHEN trim(BOTH FROM upper(chp.PAR_DESC)) = trim(BOTH FROM upper(l.lot_desc)) THEN chp.PAR_DESC " +
            "                  ELSE chp.PAR_DESC || ', ' || l.lot_desc END " +
            "    ORDER BY TREELEVEL, SEQUENCE, ID " +
            ") WHERE ROWNUM < 20000",
            resultClass = EquipmentTreeNode.class),
})
public class EquipmentTreeNode implements Serializable {

    public final static String GET_TREE = "EquipmentChildren.GET_TREE";
    public final static String GET_TREE_ASBMGR = "EquipmentChildren.GET_TREE_ASBMGR";

    @Id
    @Column(name = "ID")
    private String id;

    @Id
    @Column(name = "PARENT")
    private String parent;

    @Column(name = "NAME")
    private String name;

    @Column(name = "TYPE")
    private String type;

    @Column(name = "HAS_CHILDREN")
    private String hasChildren;

    @Transient
    private List<EquipmentChildren> parents;

    @Transient
    private Integer nodeparentid;

    /**
     *
     */
    public EquipmentTreeNode() {

    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getParent() {
        return parent;
    }

    public void setParent(String parent) {
        this.parent = parent;
    }

    public List<EquipmentChildren> getParents() {
        return parents;
    }

    public void setParents(List<EquipmentChildren> parents) {
        this.parents = parents;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getHasChildren() {
        return hasChildren;
    }

    public void setHasChildren(String hasChildren) {
        this.hasChildren = hasChildren;
    }

    public Integer getNodeparentid() {
        return nodeparentid;
    }

    public void setNodeparentid(Integer nodeparentid) {
        this.nodeparentid = nodeparentid;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((id == null) ? 0 : id.hashCode());
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        result = prime * result + ((parent == null) ? 0 : parent.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        EquipmentTreeNode other = (EquipmentTreeNode) obj;
        if (id == null) {
            if (other.id != null) {
                return false;
            }
        } else if (!id.equals(other.id)) {
            return false;
        }
        if (name == null) {
            if (other.name != null) {
                return false;
            }
        } else if (!name.equals(other.name)) {
            return false;
        }
        if (parent == null) {
            if (other.parent != null) {
                return false;
            }
        } else if (!parent.equals(other.parent)) {
            return false;
        }
        return true;
    }

}
